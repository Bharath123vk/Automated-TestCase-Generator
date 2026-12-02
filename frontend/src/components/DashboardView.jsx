import React from 'react';
import { Upload, FolderGit2, Play, Sparkles, CheckCircle2, ArrowRight, ShieldCheck, Cpu, GitBranch, RefreshCw } from 'lucide-react';

export default function DashboardView({ projects, onSelectProject, onOpenUpload, onLoadSample, loadingSample }) {
  return (
    <div className="space-y-8 animate-fade-in">
      {/* Hero Banner */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-slate-900 via-indigo-950/60 to-slate-900 border border-slate-800 p-8 sm:p-10 shadow-2xl">
        <div className="absolute top-0 right-0 -mr-16 -mt-16 w-80 h-80 rounded-full bg-sky-500/10 blur-3xl pointer-events-none" />
        <div className="relative z-10 max-w-3xl space-y-4">
          <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-sky-950/80 border border-sky-800/60 text-sky-400 text-xs font-semibold">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Hybrid Static Analysis Guided AI Test Framework</span>
          </div>
          <h1 className="text-3xl sm:text-4xl font-extrabold text-white tracking-tight leading-tight">
            Deterministic Program Analysis Meets Generative AI for Unit Testing
          </h1>
          <p className="text-slate-300 text-sm sm:text-base leading-relaxed">
            Extract AST branches, loops, and boundary clues using <strong>JavaParser</strong>. Construct context-aware prompts for JUnit 5 test generation. Compile and execute with <strong>Maven</strong>, evaluate line/branch coverage via <strong>JaCoCo</strong>, measure fault detection with <strong>PIT mutation testing</strong>, and refine tests iteratively through targeted feedback.
          </p>

          <div className="pt-2 flex flex-wrap gap-3">
            <button
              onClick={onOpenUpload}
              className="flex items-center space-x-2 px-5 py-3 rounded-xl bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white font-semibold text-sm shadow-lg shadow-sky-500/25 transition-all"
            >
              <Upload className="w-4 h-4" />
              <span>Upload Java Project (ZIP)</span>
            </button>
            <button
              onClick={onLoadSample}
              disabled={loadingSample}
              className="flex items-center space-x-2 px-5 py-3 rounded-xl bg-slate-800/90 hover:bg-slate-700/90 border border-slate-700 text-slate-200 font-semibold text-sm transition-all"
            >
              <FolderGit2 className="w-4 h-4 text-sky-400" />
              <span>{loadingSample ? 'Loading Benchmark...' : 'Load Banking Benchmark Project'}</span>
            </button>
          </div>
        </div>

        {/* Pipeline Step Badges */}
        <div className="mt-8 pt-6 border-t border-slate-800/80 grid grid-cols-2 sm:grid-cols-4 gap-4 text-xs">
          <div className="flex items-center space-x-2 text-slate-300">
            <Cpu className="w-4 h-4 text-sky-400" />
            <span>1. JavaParser AST Analysis</span>
          </div>
          <div className="flex items-center space-x-2 text-slate-300">
            <Sparkles className="w-4 h-4 text-indigo-400" />
            <span>2. Structured LLM Test Gen</span>
          </div>
          <div className="flex items-center space-x-2 text-slate-300">
            <ShieldCheck className="w-4 h-4 text-emerald-400" />
            <span>3. JaCoCo & PIT Evaluation</span>
          </div>
          <div className="flex items-center space-x-2 text-slate-300">
            <RefreshCw className="w-4 h-4 text-amber-400" />
            <span>4. Feedback Refinement Loop</span>
          </div>
        </div>
      </div>

      {/* Projects List */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-xl font-bold text-white tracking-tight flex items-center space-x-2">
            <span>Recent Projects</span>
            <span className="text-xs px-2.5 py-0.5 rounded-full bg-slate-800 text-slate-400 font-normal">
              {projects.length}
            </span>
          </h2>
        </div>

        {projects.length === 0 ? (
          <div className="p-12 text-center border border-dashed border-slate-800 rounded-2xl bg-slate-900/40">
            <FolderGit2 className="w-12 h-12 text-slate-600 mx-auto mb-3" />
            <h3 className="text-base font-semibold text-slate-300">No projects yet</h3>
            <p className="text-slate-500 text-sm mt-1 max-w-sm mx-auto">
              Upload a Java ZIP archive or load the pre-configured Banking Service benchmark to test the framework.
            </p>
            <div className="mt-4 flex justify-center gap-3">
              <button
                onClick={onLoadSample}
                className="px-4 py-2 rounded-lg bg-sky-500/10 hover:bg-sky-500/20 text-sky-400 border border-sky-800 text-xs font-semibold"
              >
                Load Banking Benchmark
              </button>
            </div>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {projects.map((proj) => (
              <div
                key={proj.id}
                onClick={() => onSelectProject(proj)}
                className="group p-5 rounded-2xl bg-slate-800/40 hover:bg-slate-800/70 border border-slate-800 hover:border-sky-500/50 transition-all cursor-pointer shadow-lg hover:shadow-sky-500/5 relative"
              >
                <div className="flex items-start justify-between">
                  <div className="w-10 h-10 rounded-xl bg-slate-700/40 flex items-center justify-center text-sky-400 group-hover:scale-110 transition-transform">
                    <FolderGit2 className="w-5 h-5" />
                  </div>
                  <span className={`px-2.5 py-0.5 rounded-full text-[11px] font-semibold border ${
                    proj.status === 'COMPLETED'
                      ? 'bg-emerald-950/80 text-emerald-400 border-emerald-800/60'
                      : proj.status === 'ANALYZED'
                      ? 'bg-sky-950/80 text-sky-400 border-sky-800/60'
                      : proj.status === 'FAILED' || proj.status === 'EXECUTION_FAILED'
                      ? 'bg-rose-950/80 text-rose-400 border-rose-800/60'
                      : 'bg-indigo-950/80 text-indigo-400 border-indigo-800/60'
                  }`}>
                    {proj.status}
                  </span>
                </div>

                <div className="mt-4">
                  <h3 className="font-bold text-base text-white group-hover:text-sky-300 transition-colors">
                    {proj.name}
                  </h3>
                  <p className="text-xs text-slate-400 mt-1 font-mono truncate">
                    {proj.rootDir || 'Project Root'}
                  </p>
                </div>

                <div className="mt-4 pt-3 border-t border-slate-700/40 flex items-center justify-between text-xs text-slate-400">
                  <span>Build: <strong className="text-slate-300">{proj.buildTool || 'MAVEN'}</strong></span>
                  <span className="flex items-center space-x-1 text-sky-400 font-medium group-hover:translate-x-1 transition-transform">
                    <span>Inspect Pipeline</span>
                    <ArrowRight className="w-3.5 h-3.5" />
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
