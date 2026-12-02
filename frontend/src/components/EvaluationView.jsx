import React, { useState } from 'react';
import { ShieldCheck, Crosshair, BarChart3, AlertTriangle, CheckCircle2, ChevronRight, Activity } from 'lucide-react';

export default function EvaluationView({ evaluationRuns, generationRuns }) {
  const [selectedEvalIndex, setSelectedEvalIndex] = useState(0);

  if (!evaluationRuns || evaluationRuns.length === 0) {
    return (
      <div className="p-12 text-center border border-slate-800 rounded-2xl bg-slate-900/40">
        <ShieldCheck className="w-12 h-12 text-slate-600 mx-auto mb-3" />
        <h3 className="text-base font-semibold text-slate-300">No evaluation runs available</h3>
        <p className="text-xs text-slate-500 mt-1">Execute generated tests and run JaCoCo + PIT evaluation to view metrics.</p>
      </div>
    );
  }

  const activeEval = evaluationRuns[selectedEvalIndex] || evaluationRuns[evaluationRuns.length - 1];

  let jacocoData = null;
  let pitData = null;
  try {
    if (activeEval.jacocoDetails) jacocoData = JSON.parse(activeEval.jacocoDetails);
  } catch (e) {}
  try {
    if (activeEval.pitDetails) pitData = JSON.parse(activeEval.pitDetails);
  } catch (e) {}

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Run Selector Tabs */}
      <div className="flex items-center space-x-2 pb-2 border-b border-slate-800">
        <span className="text-xs font-semibold text-slate-400 mr-2">Evaluation Cycle:</span>
        {evaluationRuns.map((ev, idx) => (
          <button
            key={ev.id || idx}
            onClick={() => setSelectedEvalIndex(idx)}
            className={`px-3.5 py-1.5 rounded-xl text-xs font-semibold transition-all ${
              selectedEvalIndex === idx
                ? 'bg-emerald-500 text-white shadow-md shadow-emerald-500/20'
                : 'bg-slate-800 text-slate-400 hover:text-slate-200'
            }`}
          >
            Run #{idx + 1}
          </button>
        ))}
      </div>

      {/* Primary Metrics Banner */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
        {/* Line Coverage */}
        <div className="p-5 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">JaCoCo Line Coverage</span>
            <Activity className="w-4 h-4 text-emerald-400" />
          </div>
          <div className="flex items-baseline space-x-2">
            <span className="text-3xl font-extrabold text-white">
              {(activeEval.lineCoverage || 0).toFixed(1)}%
            </span>
            {jacocoData && (
              <span className="text-xs text-slate-400">
                ({jacocoData.coveredLines} / {jacocoData.totalLines} lines)
              </span>
            )}
          </div>
          <div className="w-full bg-slate-900 rounded-full h-2.5 overflow-hidden">
            <div
              className="bg-emerald-500 h-2.5 rounded-full transition-all duration-500"
              style={{ width: `${Math.min(100, Math.max(0, activeEval.lineCoverage || 0))}%` }}
            />
          </div>
        </div>

        {/* Branch Coverage */}
        <div className="p-5 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">JaCoCo Branch Coverage</span>
            <BarChart3 className="w-4 h-4 text-sky-400" />
          </div>
          <div className="flex items-baseline space-x-2">
            <span className="text-3xl font-extrabold text-white">
              {(activeEval.branchCoverage || 0).toFixed(1)}%
            </span>
            {jacocoData && (
              <span className="text-xs text-slate-400">
                ({jacocoData.coveredBranches} / {jacocoData.totalBranches} branches)
              </span>
            )}
          </div>
          <div className="w-full bg-slate-900 rounded-full h-2.5 overflow-hidden">
            <div
              className="bg-sky-500 h-2.5 rounded-full transition-all duration-500"
              style={{ width: `${Math.min(100, Math.max(0, activeEval.branchCoverage || 0))}%` }}
            />
          </div>
        </div>

        {/* Mutation Score */}
        <div className="p-5 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-3">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">PIT Mutation Score</span>
            <Crosshair className="w-4 h-4 text-amber-400" />
          </div>
          <div className="flex items-baseline space-x-2">
            <span className="text-3xl font-extrabold text-white">
              {(activeEval.mutationScore || 0).toFixed(1)}%
            </span>
            <span className="text-xs text-slate-400">
              ({activeEval.killedMutants || 0} killed, {activeEval.survivedMutants || 0} survived)
            </span>
          </div>
          <div className="w-full bg-slate-900 rounded-full h-2.5 overflow-hidden">
            <div
              className="bg-amber-500 h-2.5 rounded-full transition-all duration-500"
              style={{ width: `${Math.min(100, Math.max(0, activeEval.mutationScore || 0))}%` }}
            />
          </div>
        </div>
      </div>

      {/* JaCoCo Class Details */}
      {jacocoData?.classCoverages && jacocoData.classCoverages.length > 0 && (
        <div className="p-5 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-4">
          <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider">
            JaCoCo Class Coverage Breakdown
          </h4>
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-slate-900/60 text-slate-400 text-[11px] uppercase tracking-wider">
                <tr>
                  <th className="py-2.5 px-4 rounded-l-lg">Class</th>
                  <th className="py-2.5 px-4">Line Coverage</th>
                  <th className="py-2.5 px-4">Branch Coverage</th>
                  <th className="py-2.5 px-4 rounded-r-lg">Uncovered Branches</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {jacocoData.classCoverages.map((cls, idx) => (
                  <tr key={idx} className="hover:bg-slate-800/30">
                    <td className="py-3 px-4 font-mono font-semibold text-white">{cls.className}</td>
                    <td className="py-3 px-4">{cls.lineCoverage.toFixed(1)}%</td>
                    <td className="py-3 px-4">{cls.branchCoverage.toFixed(1)}%</td>
                    <td className="py-3 px-4">
                      {cls.missedBranches > 0 ? (
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-rose-950 text-rose-300 border border-rose-800">
                          {cls.missedBranches} missed
                        </span>
                      ) : (
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-emerald-950 text-emerald-300 border border-emerald-800">
                          All covered
                        </span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* PIT Mutant Detail Table */}
      {pitData?.mutants && pitData.mutants.length > 0 && (
        <div className="p-5 rounded-2xl bg-slate-800/40 border border-slate-800 space-y-4">
          <div className="flex items-center justify-between">
            <h4 className="text-xs font-bold text-slate-300 uppercase tracking-wider">
              PIT Mutation Testing Analysis ({pitData.mutants.length} injected mutants)
            </h4>
            <div className="flex items-center space-x-2 text-xs">
              <span className="px-2 py-0.5 rounded bg-emerald-950 text-emerald-400 border border-emerald-800">
                {pitData.killedMutants} Killed
              </span>
              <span className="px-2 py-0.5 rounded bg-rose-950 text-rose-400 border border-rose-800">
                {pitData.survivedMutants} Survived
              </span>
            </div>
          </div>

          <div className="overflow-x-auto max-h-96">
            <table className="w-full text-left text-xs text-slate-300">
              <thead className="bg-slate-900/60 text-slate-400 text-[11px] uppercase tracking-wider sticky top-0">
                <tr>
                  <th className="py-2.5 px-3">Status</th>
                  <th className="py-2.5 px-3">Mutated Class & Method</th>
                  <th className="py-2.5 px-3">Line</th>
                  <th className="py-2.5 px-3">Mutator Operator</th>
                  <th className="py-2.5 px-3">Description</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {pitData.mutants.map((mutant, idx) => (
                  <tr key={idx} className="hover:bg-slate-800/30">
                    <td className="py-2.5 px-3">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        mutant.status === 'KILLED'
                          ? 'bg-emerald-950 text-emerald-300 border border-emerald-800'
                          : 'bg-rose-950 text-rose-300 border border-rose-800'
                      }`}>
                        {mutant.status}
                      </span>
                    </td>
                    <td className="py-2.5 px-3 font-mono font-semibold text-white">
                      {mutant.mutatedClass}.{mutant.mutatedMethod}()
                    </td>
                    <td className="py-2.5 px-3 font-mono text-slate-400">{mutant.lineNumber}</td>
                    <td className="py-2.5 px-3 font-mono text-sky-300">{mutant.mutator}</td>
                    <td className="py-2.5 px-3 text-slate-400 truncate max-w-xs">{mutant.description}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
