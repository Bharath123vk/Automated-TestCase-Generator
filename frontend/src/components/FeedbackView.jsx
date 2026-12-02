import React from 'react';
import { RefreshCw, AlertCircle, Crosshair, GitBranch, ArrowRight, CheckCircle2 } from 'lucide-react';

export default function FeedbackView({ feedbackItems, onTriggerRefine, refining }) {
  if (!feedbackItems || feedbackItems.length === 0) {
    return (
      <div className="p-12 text-center border border-slate-800 rounded-2xl bg-slate-900/40">
        <CheckCircle2 className="w-12 h-12 text-emerald-500 mx-auto mb-3" />
        <h3 className="text-base font-semibold text-slate-200">No active feedback gaps</h3>
        <p className="text-xs text-slate-500 mt-1">
          Either no evaluation has run yet, or all branches are covered and all mutants have been killed!
        </p>
      </div>
    );
  }

  const branchItems = feedbackItems.filter((i) => i.category === 'UNCOVERED_BRANCH');
  const mutantItems = feedbackItems.filter((i) => i.category === 'SURVIVING_MUTANT');
  const errorItems = feedbackItems.filter((i) => i.category === 'COMPILATION_ERROR' || i.category === 'RUNTIME_FAILURE');

  return (
    <div className="space-y-6 animate-fade-in">
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h3 className="text-xl font-bold text-white tracking-tight flex items-center space-x-2">
            <RefreshCw className="w-5 h-5 text-amber-400" />
            <span>Refinement Engine Feedback Backlog</span>
            <span className="text-xs px-2 py-0.5 rounded-full bg-slate-800 text-slate-400">
              {feedbackItems.length} items
            </span>
          </h3>
          <p className="text-xs text-slate-400 mt-1">
            Deterministic evaluation gaps translated into targeted instructions for subsequent LLM iterations.
          </p>
        </div>

        {onTriggerRefine && (
          <button
            onClick={onTriggerRefine}
            disabled={refining}
            className="flex items-center space-x-2 px-5 py-2.5 rounded-xl bg-gradient-to-r from-amber-500 to-orange-600 hover:from-amber-400 hover:to-orange-500 text-white font-semibold text-xs shadow-lg shadow-amber-500/20 disabled:opacity-50 transition-all"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${refining ? 'animate-spin' : ''}`} />
            <span>{refining ? 'Refining Test Suite...' : 'Trigger Refinement Cycle (Next Iteration)'}</span>
          </button>
        )}
      </div>

      {/* Summary Category Badges */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="p-4 rounded-xl bg-slate-800/40 border border-slate-800">
          <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">
            Uncovered Branches
          </span>
          <div className="text-2xl font-bold text-sky-400 mt-1">{branchItems.length}</div>
        </div>
        <div className="p-4 rounded-xl bg-slate-800/40 border border-slate-800">
          <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">
            Surviving Mutants
          </span>
          <div className="text-2xl font-bold text-amber-400 mt-1">{mutantItems.length}</div>
        </div>
        <div className="p-4 rounded-xl bg-slate-800/40 border border-slate-800">
          <span className="text-[11px] font-semibold text-slate-400 uppercase tracking-wider block">
            Execution / Build Diagnostics
          </span>
          <div className="text-2xl font-bold text-rose-400 mt-1">{errorItems.length}</div>
        </div>
      </div>

      {/* Detailed Feedback Items List */}
      <div className="space-y-3">
        {feedbackItems.map((item, idx) => (
          <div
            key={item.id || idx}
            className="p-4 rounded-2xl bg-slate-800/50 border border-slate-700/80 space-y-2.5 transition-all hover:border-slate-600"
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center space-x-2">
                <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold border ${
                  item.category === 'UNCOVERED_BRANCH'
                    ? 'bg-sky-950 text-sky-300 border-sky-800'
                    : item.category === 'SURVIVING_MUTANT'
                    ? 'bg-amber-950 text-amber-300 border-amber-800'
                    : 'bg-rose-950 text-rose-300 border-rose-800'
                }`}>
                  {item.category}
                </span>
                <span className="font-mono text-xs font-semibold text-white truncate">{item.target}</span>
              </div>
            </div>

            <div className="text-xs text-slate-300">
              <span className="text-slate-400 font-medium">Issue: </span>
              {item.description}
            </div>

            <div className="p-2.5 rounded-xl bg-slate-900 border border-slate-800 flex items-start space-x-2 text-xs">
              <ArrowRight className="w-4 h-4 text-emerald-400 shrink-0 mt-0.5" />
              <div>
                <span className="text-emerald-400 font-semibold">Refinement Action: </span>
                <span className="text-slate-200">{item.refinementAction}</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
