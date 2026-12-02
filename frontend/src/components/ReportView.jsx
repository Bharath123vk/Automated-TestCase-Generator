import React, { useState } from 'react';
import { Download, FileCheck, CheckCircle2, TrendingUp, Terminal, Shield, Award } from 'lucide-react';
import { getDownloadUrl } from '../services/api';

export default function ReportView({ reportData, projectId }) {
  const [showLogs, setShowLogs] = useState(false);

  if (!reportData || !reportData.project) {
    return (
      <div className="p-12 text-center border border-slate-800 rounded-2xl bg-slate-900/40">
        <Award className="w-12 h-12 text-slate-600 mx-auto mb-3" />
        <h3 className="text-base font-semibold text-slate-300">No report generated yet</h3>
        <p className="text-xs text-slate-500 mt-1">Execute the pipeline or evaluation to generate the final report.</p>
      </div>
    );
  }

  const { project, analysisRun, generationRuns, testArtifacts, evaluationRuns } = reportData;
  const latestEval = evaluationRuns?.[evaluationRuns.length - 1];
  const initialEval = evaluationRuns?.[0];

  const lineImprovement = (latestEval && initialEval) ? (latestEval.lineCoverage - initialEval.lineCoverage) : 0;
  const branchImprovement = (latestEval && initialEval) ? (latestEval.branchCoverage - initialEval.branchCoverage) : 0;
  const mutationImprovement = (latestEval && initialEval) ? (latestEval.mutationScore - initialEval.mutationScore) : 0;

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Executive Summary Card */}
      <div className="p-6 sm:p-8 rounded-3xl bg-gradient-to-br from-slate-900 via-slate-800/80 to-slate-900 border border-slate-700/80 shadow-2xl relative overflow-hidden">
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div className="space-y-2 max-w-xl">
            <div className="inline-flex items-center space-x-2 px-3 py-1 rounded-full bg-emerald-950/80 border border-emerald-800 text-emerald-400 text-xs font-semibold">
              <CheckCircle2 className="w-3.5 h-3.5" />
              <span>Automated Test Generation & Evaluation Report</span>
            </div>
            <h2 className="text-2xl font-black text-white tracking-tight">
              {project.name}
            </h2>
            <p className="text-xs text-slate-300">
              Completed {generationRuns?.length || 1} pipeline iteration(s) guided by JavaParser static analysis facts and JaCoCo/PIT feedback loops.
            </p>
          </div>

          <a
            href={getDownloadUrl(projectId)}
            download
            className="flex items-center space-x-2 px-6 py-3.5 rounded-xl bg-gradient-to-r from-emerald-500 to-teal-600 hover:from-emerald-400 hover:to-teal-500 text-white font-bold text-sm shadow-xl shadow-emerald-500/20 transition-all"
          >
            <Download className="w-4 h-4" />
            <span>Download Refined Test Suite (.ZIP)</span>
          </a>
        </div>

        {/* Highlight Stats */}
        <div className="mt-8 grid grid-cols-2 sm:grid-cols-4 gap-4 pt-6 border-t border-slate-700/60">
          <div>
            <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">Final Line Coverage</span>
            <div className="text-2xl font-black text-emerald-400 mt-1">
              {(latestEval?.lineCoverage || 0).toFixed(1)}%
            </div>
            {lineImprovement > 0 && (
              <span className="text-[11px] text-emerald-400 font-semibold flex items-center space-x-1 mt-0.5">
                <TrendingUp className="w-3 h-3" />
                <span>+{lineImprovement.toFixed(1)}% gain</span>
              </span>
            )}
          </div>

          <div>
            <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">Final Branch Coverage</span>
            <div className="text-2xl font-black text-sky-400 mt-1">
              {(latestEval?.branchCoverage || 0).toFixed(1)}%
            </div>
            {branchImprovement > 0 && (
              <span className="text-[11px] text-sky-400 font-semibold flex items-center space-x-1 mt-0.5">
                <TrendingUp className="w-3 h-3" />
                <span>+{branchImprovement.toFixed(1)}% gain</span>
              </span>
            )}
          </div>

          <div>
            <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">Final Mutation Score</span>
            <div className="text-2xl font-black text-amber-400 mt-1">
              {(latestEval?.mutationScore || 0).toFixed(1)}%
            </div>
            {mutationImprovement > 0 && (
              <span className="text-[11px] text-amber-400 font-semibold flex items-center space-x-1 mt-0.5">
                <TrendingUp className="w-3 h-3" />
                <span>+{mutationImprovement.toFixed(1)}% gain</span>
              </span>
            )}
          </div>

          <div>
            <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">Mutants Defeated</span>
            <div className="text-2xl font-black text-purple-400 mt-1">
              {latestEval?.killedMutants || 0} Killed
            </div>
            <span className="text-[11px] text-slate-400 mt-0.5 block">
              {latestEval?.survivedMutants || 0} surviving
            </span>
          </div>
        </div>
      </div>

      {/* Iteration Progression Comparison Table */}
      {evaluationRuns && evaluationRuns.length > 0 && (
        <div className="p-6 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-4">
          <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider">
            Iteration Progression & Feedback Impact
          </h4>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-slate-900/60 text-slate-400 text-[11px] uppercase tracking-wider">
                <tr>
                  <th className="py-2.5 px-4 rounded-l-lg">Iteration</th>
                  <th className="py-2.5 px-4">Line Coverage</th>
                  <th className="py-2.5 px-4">Branch Coverage</th>
                  <th className="py-2.5 px-4">Mutation Score</th>
                  <th className="py-2.5 px-4">Killed Mutants</th>
                  <th className="py-2.5 px-4 rounded-r-lg">Survived Mutants</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {evaluationRuns.map((ev, i) => (
                  <tr key={i} className="hover:bg-slate-800/30">
                    <td className="py-3 px-4 font-bold text-white">Iteration #{i + 1}</td>
                    <td className="py-3 px-4 text-emerald-400 font-mono font-semibold">
                      {ev.lineCoverage.toFixed(1)}%
                    </td>
                    <td className="py-3 px-4 text-sky-400 font-mono font-semibold">
                      {ev.branchCoverage.toFixed(1)}%
                    </td>
                    <td className="py-3 px-4 text-amber-400 font-mono font-semibold">
                      {ev.mutationScore.toFixed(1)}%
                    </td>
                    <td className="py-3 px-4 font-mono">{ev.killedMutants}</td>
                    <td className="py-3 px-4 font-mono text-slate-400">{ev.survivedMutants}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Generated Test Artifacts List */}
      {testArtifacts && testArtifacts.length > 0 && (
        <div className="p-6 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-4">
          <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider">
            Refined Test Artifacts ({testArtifacts.length})
          </h4>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {testArtifacts.map((art, idx) => (
              <div key={idx} className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800 flex items-center justify-between">
                <div className="flex items-center space-x-2.5">
                  <FileCheck className="w-4 h-4 text-emerald-400" />
                  <div>
                    <div className="font-mono text-xs font-semibold text-white">{art.className}.java</div>
                    <div className="text-[10px] text-slate-500 truncate max-w-xs">{art.filePath}</div>
                  </div>
                </div>
                <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-950 text-emerald-300 border border-emerald-800">
                  {art.compileStatus || 'SUCCESS'}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
