import React, { useState, useEffect } from 'react';
import Navbar from './components/Navbar';
import SettingsModal from './components/SettingsModal';
import DashboardView from './components/DashboardView';
import UploadView from './components/UploadView';
import AnalysisView from './components/AnalysisView';
import GenerationView from './components/GenerationView';
import EvaluationView from './components/EvaluationView';
import FeedbackView from './components/FeedbackView';
import ReportView from './components/ReportView';
import {
  getProjects,
  loadSampleProject,
  analyzeProject,
  generateTests,
  executeTests,
  evaluateTests,
  refineTests,
  runFullPipeline,
  getReport
} from './services/api';
import {
  LayoutDashboard,
  Upload,
  Cpu,
  Sparkles,
  ShieldCheck,
  RefreshCw,
  Award,
  Play,
  Loader2,
  CheckCircle2,
  AlertCircle
} from 'lucide-react';

export default function App() {
  const [currentTab, setCurrentTab] = useState('dashboard');
  const [projects, setProjects] = useState([]);
  const [activeProject, setActiveProject] = useState(null);
  const [pipelineData, setPipelineData] = useState(null);
  const [analysisResult, setAnalysisResult] = useState(null);

  const [loadingProjects, setLoadingProjects] = useState(false);
  const [loadingSample, setLoadingSample] = useState(false);
  const [runningAction, setRunningAction] = useState(null);
  const [actionMessage, setActionMessage] = useState(null);
  const [errorMessage, setErrorMessage] = useState(null);
  const [isSettingsOpen, setIsSettingsOpen] = useState(false);

  useEffect(() => {
    fetchProjects();
  }, []);

  const fetchProjects = async () => {
    setLoadingProjects(true);
    try {
      const data = await getProjects();
      setProjects(data);
      if (!activeProject && data.length > 0) {
        selectProject(data[0]);
      }
    } catch (e) {
      console.error(e);
    } finally {
      setLoadingProjects(false);
    }
  };

  const selectProject = async (project) => {
    setActiveProject(project);
    setErrorMessage(null);
    try {
      const report = await getReport(project.id);
      setPipelineData(report);
      // Format analysisResult if available
      if (report.analysisRun && report.methodAnalyses) {
        const classMap = new Map();
        report.methodAnalyses.forEach((ma) => {
          if (!classMap.has(ma.className)) {
            classMap.set(ma.className, {
              className: ma.className.substring(ma.className.lastIndexOf('.') + 1),
              fullQualifiedName: ma.className,
              packageName: ma.className.includes('.') ? ma.className.substring(0, ma.className.lastIndexOf('.')) : '',
              imports: [],
              methods: []
            });
          }
          let parsedBoundaries = [];
          try {
            if (ma.boundaryClues) parsedBoundaries = JSON.parse(ma.boundaryClues);
          } catch (e) {}

          let parsedParams = [];
          try {
            if (ma.parametersJson) parsedParams = JSON.parse(ma.parametersJson);
          } catch (e) {}

          classMap.get(ma.className).methods.push({
            methodName: ma.methodName,
            signature: ma.signature,
            returnType: ma.returnType,
            cyclomaticComplexity: ma.cyclomaticComplexity || 1,
            parameters: parsedParams,
            branches: Array(ma.branchCount || 0).fill(0).map((_, i) => ({
              type: 'BRANCH',
              condition: 'Branch decision #' + (i + 1),
              lineNumber: i + 10
            })),
            boundaryClues: parsedBoundaries,
            exceptions: ma.exceptionSummary ? [ma.exceptionSummary] : [],
            loops: Array(ma.loopCount || 0).fill(0).map((_, i) => 'Loop #' + (i + 1)),
            sourceCode: ma.sourceCode || '// Source code'
          });
        });

        setAnalysisResult({
          projectId: project.id,
          totalClasses: report.analysisRun.totalClasses,
          totalMethods: report.analysisRun.totalMethods,
          totalBranches: report.analysisRun.totalBranches,
          totalBoundaryClues: report.analysisRun.totalBoundaryClues,
          classes: Array.from(classMap.values())
        });
      }
    } catch (e) {
      console.warn('Could not load existing report', e);
    }
  };

  const handleLoadSample = async () => {
    setLoadingSample(true);
    setErrorMessage(null);
    try {
      const proj = await loadSampleProject();
      await fetchProjects();
      await selectProject(proj);
      setCurrentTab('analysis');
      // Proactively run analysis
      handleAnalyze(proj.id);
    } catch (err) {
      setErrorMessage('Failed to load sample project: ' + err.message);
    } finally {
      setLoadingSample(false);
    }
  };

  const refreshProjectData = async (projectId) => {
    try {
      const report = await getReport(projectId);
      setPipelineData(report);
      if (report.project) {
        setActiveProject(report.project);
      }
    } catch (e) {}
  };

  // Step-by-step actions
  const handleAnalyze = async (projId = activeProject?.id) => {
    if (!projId) return;
    setRunningAction('analyze');
    setActionMessage('Parsing Java AST using JavaParser...');
    setErrorMessage(null);
    try {
      const result = await analyzeProject(projId);
      setAnalysisResult(result);
      await refreshProjectData(projId);
      setCurrentTab('analysis');
      setActionMessage('AST static analysis completed successfully.');
      setTimeout(() => setActionMessage(null), 3000);
    } catch (e) {
      setErrorMessage(e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const handleGenerate = async () => {
    if (!activeProject) return;
    setRunningAction('generate');
    setActionMessage('Constructing structured prompts and generating JUnit 5 tests...');
    setErrorMessage(null);
    try {
      await generateTests(activeProject.id, 1);
      await refreshProjectData(activeProject.id);
      setCurrentTab('generation');
      setActionMessage('Test generation completed.');
      setTimeout(() => setActionMessage(null), 3000);
    } catch (e) {
      setErrorMessage(e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const handleExecute = async () => {
    if (!activeProject) return;
    setRunningAction('execute');
    setActionMessage('Compiling and executing tests with Maven...');
    setErrorMessage(null);
    try {
      await executeTests(activeProject.id);
      await refreshProjectData(activeProject.id);
      setActionMessage('Build and test execution completed.');
      setTimeout(() => setActionMessage(null), 3000);
    } catch (e) {
      setErrorMessage(e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const handleEvaluate = async () => {
    if (!activeProject) return;
    setRunningAction('evaluate');
    setActionMessage('Executing JaCoCo coverage and PIT mutation testing...');
    setErrorMessage(null);
    try {
      await evaluateTests(activeProject.id);
      await refreshProjectData(activeProject.id);
      setCurrentTab('evaluation');
      setActionMessage('Coverage and mutation metrics evaluated.');
      setTimeout(() => setActionMessage(null), 3000);
    } catch (e) {
      setErrorMessage(e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const handleRefine = async () => {
    if (!activeProject) return;
    setRunningAction('refine');
    setActionMessage('Running feedback refinement cycle for targeted mutant/branch coverage...');
    setErrorMessage(null);
    try {
      await refineTests(activeProject.id);
      await refreshProjectData(activeProject.id);
      setCurrentTab('report');
      setActionMessage('Refinement iteration completed.');
      setTimeout(() => setActionMessage(null), 3000);
    } catch (e) {
      setErrorMessage(e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const handleFullPipeline = async () => {
    if (!activeProject) return;
    setRunningAction('pipeline');
    setActionMessage('Running Full Automated Pipeline (AST Analysis → Gen → Compile → JaCoCo → PIT → Feedback Loop)...');
    setErrorMessage(null);
    try {
      const summary = await runFullPipeline(activeProject.id, 2);
      setPipelineData(summary);
      await selectProject(summary.project);
      setCurrentTab('report');
      setActionMessage('Full iterative pipeline completed successfully!');
      setTimeout(() => setActionMessage(null), 4000);
    } catch (e) {
      setErrorMessage('Pipeline failed: ' + e.message);
    } finally {
      setRunningAction(null);
    }
  };

  const tabs = [
    { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { id: 'upload', label: '1. Upload', icon: Upload },
    { id: 'analysis', label: '2. AST Analysis', icon: Cpu },
    { id: 'generation', label: '3. Test Gen', icon: Sparkles },
    { id: 'evaluation', label: '4. Evaluation', icon: ShieldCheck },
    { id: 'feedback', label: '5. Feedback Loop', icon: RefreshCw },
    { id: 'report', label: '6. Final Report', icon: Award },
  ];

  return (
    <div className="min-h-screen bg-slate-950 text-slate-100 flex flex-col font-['Plus_Jakarta_Sans',sans-serif]">
      {/* Top Navigation */}
      <Navbar
        onOpenSettings={() => setIsSettingsOpen(true)}
        currentTab={currentTab}
        setCurrentTab={setCurrentTab}
        activeProject={activeProject}
      />

      {/* Main Container */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 w-full flex-1 flex flex-col space-y-6">
        {/* Navigation Tabs Bar */}
        <div className="flex items-center space-x-1 overflow-x-auto pb-2 border-b border-slate-800/80">
          {tabs.map((tab) => {
            const Icon = tab.icon;
            const isActive = currentTab === tab.id;
            return (
              <button
                key={tab.id}
                onClick={() => setCurrentTab(tab.id)}
                className={`flex items-center space-x-2 px-3.5 py-2 rounded-xl text-xs font-semibold shrink-0 transition-all ${
                  isActive
                    ? 'bg-sky-500/20 text-sky-400 border border-sky-500/40 shadow-sm'
                    : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/50'
                }`}
              >
                <Icon className="w-4 h-4" />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </div>

        {/* Global Action & Control Header for Active Project */}
        {activeProject && currentTab !== 'dashboard' && (
          <div className="p-4 rounded-2xl bg-slate-900 border border-slate-800 flex flex-wrap items-center justify-between gap-4 shadow-lg">
            <div className="flex items-center space-x-3">
              <div className="w-9 h-9 rounded-xl bg-sky-950 border border-sky-800/50 flex items-center justify-center text-sky-400 font-bold text-xs">
                {activeProject.id}
              </div>
              <div>
                <h3 className="font-bold text-sm text-white">{activeProject.name}</h3>
                <span className="text-[11px] text-slate-400 font-mono">
                  Build: {activeProject.buildTool} • Status: {activeProject.status}
                </span>
              </div>
            </div>

            {/* Pipeline Execution Controls */}
            <div className="flex flex-wrap items-center gap-2">
              <button
                onClick={handleFullPipeline}
                disabled={!!runningAction}
                className="flex items-center space-x-1.5 px-4 py-2 rounded-xl bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white font-bold text-xs shadow-md shadow-sky-500/20 disabled:opacity-50 transition-all"
              >
                {runningAction === 'pipeline' ? (
                  <Loader2 className="w-3.5 h-3.5 animate-spin" />
                ) : (
                  <Play className="w-3.5 h-3.5 fill-current" />
                )}
                <span>Run Automated Pipeline (Loop)</span>
              </button>

              <div className="h-6 w-px bg-slate-800 hidden sm:block" />

              {/* Step-by-Step Buttons */}
              <button
                onClick={() => handleAnalyze()}
                disabled={!!runningAction}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-300 font-medium border border-slate-700 disabled:opacity-50"
              >
                {runningAction === 'analyze' ? 'Analyzing...' : 'AST Analyze'}
              </button>
              <button
                onClick={handleGenerate}
                disabled={!!runningAction}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-300 font-medium border border-slate-700 disabled:opacity-50"
              >
                {runningAction === 'generate' ? 'Generating...' : 'Generate Tests'}
              </button>
              <button
                onClick={handleExecute}
                disabled={!!runningAction}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-300 font-medium border border-slate-700 disabled:opacity-50"
              >
                {runningAction === 'execute' ? 'Compiling...' : 'Execute (Maven)'}
              </button>
              <button
                onClick={handleEvaluate}
                disabled={!!runningAction}
                className="px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-300 font-medium border border-slate-700 disabled:opacity-50"
              >
                {runningAction === 'evaluate' ? 'Evaluating...' : 'JaCoCo + PIT'}
              </button>
              <button
                onClick={handleRefine}
                disabled={!!runningAction}
                className="px-3 py-1.5 rounded-lg bg-amber-950/70 hover:bg-amber-900/80 text-xs text-amber-300 font-medium border border-amber-800/60 disabled:opacity-50"
              >
                {runningAction === 'refine' ? 'Refining...' : 'Refine (Cycle)'}
              </button>
            </div>
          </div>
        )}

        {/* Global Action Messages / Errors */}
        {actionMessage && (
          <div className="p-3.5 rounded-xl bg-sky-950/80 border border-sky-800/80 text-sky-200 text-xs flex items-center space-x-2.5 animate-fade-in">
            {runningAction ? (
              <Loader2 className="w-4 h-4 animate-spin text-sky-400 shrink-0" />
            ) : (
              <CheckCircle2 className="w-4 h-4 text-emerald-400 shrink-0" />
            )}
            <span className="font-medium">{actionMessage}</span>
          </div>
        )}

        {errorMessage && (
          <div className="p-3.5 rounded-xl bg-rose-950/80 border border-rose-800 text-rose-300 text-xs flex items-center space-x-2.5 animate-fade-in">
            <AlertCircle className="w-4 h-4 text-rose-400 shrink-0" />
            <span className="font-medium">{errorMessage}</span>
          </div>
        )}

        {/* Tab View Content */}
        <div className="flex-1">
          {currentTab === 'dashboard' && (
            <DashboardView
              projects={projects}
              onSelectProject={(p) => {
                selectProject(p);
                setCurrentTab('analysis');
              }}
              onOpenUpload={() => setCurrentTab('upload')}
              onLoadSample={handleLoadSample}
              loadingSample={loadingSample}
            />
          )}

          {currentTab === 'upload' && (
            <UploadView
              onProjectCreated={async (p) => {
                await fetchProjects();
                await selectProject(p);
                setCurrentTab('analysis');
              }}
              onCancel={() => setCurrentTab('dashboard')}
            />
          )}

          {currentTab === 'analysis' && (
            <AnalysisView analysisResult={analysisResult} />
          )}

          {currentTab === 'generation' && (
            <GenerationView
              generationRuns={pipelineData?.generationRuns}
              testArtifacts={pipelineData?.testArtifacts}
            />
          )}

          {currentTab === 'evaluation' && (
            <EvaluationView
              evaluationRuns={pipelineData?.evaluationRuns}
              generationRuns={pipelineData?.generationRuns}
            />
          )}

          {currentTab === 'feedback' && (
            <FeedbackView
              feedbackItems={pipelineData?.feedbackItems}
              onTriggerRefine={handleRefine}
              refining={runningAction === 'refine'}
            />
          )}

          {currentTab === 'report' && (
            <ReportView
              reportData={pipelineData}
              projectId={activeProject?.id}
            />
          )}
        </div>
      </div>

      {/* Settings Modal */}
      <SettingsModal
        isOpen={isSettingsOpen}
        onClose={() => setIsSettingsOpen(false)}
      />

      {/* Footer */}
      <footer className="border-t border-slate-800/80 py-4 text-center text-xs text-slate-500 bg-slate-950">
        Hybrid Static Analysis Guided AI Framework • JavaParser • JUnit 5 • JaCoCo • PIT • Spring Boot • React
      </footer>
    </div>
  );
}
