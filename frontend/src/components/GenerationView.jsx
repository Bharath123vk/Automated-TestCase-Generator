import React, { useState } from 'react';
import { Sparkles, FileCode, Copy, Check, Eye, ChevronRight, Terminal } from 'lucide-react';

export default function GenerationView({ generationRuns, testArtifacts }) {
  const [selectedIteration, setSelectedIteration] = useState(1);
  const [selectedArtifactIndex, setSelectedArtifactIndex] = useState(0);
  const [copied, setCopied] = useState(false);
  const [showPrompt, setShowPrompt] = useState(false);

  if (!generationRuns || generationRuns.length === 0) {
    return (
      <div className="p-12 text-center border border-slate-800 rounded-2xl bg-slate-900/40">
        <Sparkles className="w-12 h-12 text-slate-600 mx-auto mb-3" />
        <h3 className="text-base font-semibold text-slate-300">No test suites generated yet</h3>
        <p className="text-xs text-slate-500 mt-1">Run test generation to produce JUnit 5 test cases from static analysis.</p>
      </div>
    );
  }

  const activeRun = generationRuns.find((r) => r.iteration === selectedIteration) || generationRuns[generationRuns.length - 1];
  const activeArtifacts = testArtifacts?.filter((a) => a.generationRunId === activeRun.id) || [];
  const currentArtifact = activeArtifacts[selectedArtifactIndex] || activeArtifacts[0];

  const handleCopy = () => {
    if (currentArtifact?.testCode) {
      navigator.clipboard.writeText(currentArtifact.testCode);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    }
  };

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header & Iteration Tabs */}
      <div className="flex flex-wrap items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div className="flex items-center space-x-3">
          <div className="flex items-center space-x-1 p-1 rounded-xl bg-slate-800/80 border border-slate-700">
            {generationRuns.map((run) => (
              <button
                key={run.id}
                onClick={() => {
                  setSelectedIteration(run.iteration);
                  setSelectedArtifactIndex(0);
                }}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                  (activeRun.iteration === run.iteration)
                    ? 'bg-sky-500 text-white shadow-sm'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                Iteration {run.iteration}
              </button>
            ))}
          </div>

          <div className="hidden sm:flex items-center space-x-2 text-xs text-slate-400">
            <span>Model:</span>
            <span className="font-mono px-2 py-0.5 rounded bg-slate-800 text-sky-400 border border-slate-700">
              {activeRun.modelProvider || 'RULE_BASED'} / {activeRun.modelName || 'AstSynthesizer'}
            </span>
          </div>
        </div>

        <div className="flex items-center space-x-2">
          {activeRun.promptText && (
            <button
              onClick={() => setShowPrompt(!showPrompt)}
              className="flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-medium border border-slate-700"
            >
              <Eye className="w-3.5 h-3.5 text-sky-400" />
              <span>{showPrompt ? 'Hide LLM Prompt' : 'View LLM Prompt'}</span>
            </button>
          )}

          <button
            onClick={handleCopy}
            disabled={!currentArtifact}
            className="flex items-center space-x-1.5 px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 text-xs font-medium border border-slate-700"
          >
            {copied ? (
              <>
                <Check className="w-3.5 h-3.5 text-emerald-400" />
                <span className="text-emerald-400">Copied!</span>
              </>
            ) : (
              <>
                <Copy className="w-3.5 h-3.5 text-slate-400" />
                <span>Copy Code</span>
              </>
            )}
          </button>
        </div>
      </div>

      {/* Prompt Inspector Drawer */}
      {showPrompt && activeRun.promptText && (
        <div className="p-4 rounded-2xl bg-slate-900 border border-indigo-900/60 space-y-2">
          <div className="flex items-center space-x-2 text-xs font-bold text-indigo-400 uppercase tracking-wider">
            <Terminal className="w-4 h-4" />
            <span>Structured Prompt Dispatched to AI Model (JavaParser Context Injected)</span>
          </div>
          <pre className="p-3 rounded-xl bg-slate-950 border border-slate-800 text-xs text-slate-300 font-mono overflow-x-auto max-h-60 leading-relaxed">
            {activeRun.promptText}
          </pre>
        </div>
      )}

      {/* Artifact Files Selector */}
      {activeArtifacts.length > 0 && (
        <div className="flex items-center space-x-2 overflow-x-auto">
          {activeArtifacts.map((art, idx) => (
            <button
              key={art.id || idx}
              onClick={() => setSelectedArtifactIndex(idx)}
              className={`px-3 py-2 rounded-xl text-xs font-mono font-medium flex items-center space-x-2 shrink-0 transition-all ${
                selectedArtifactIndex === idx
                  ? 'bg-slate-800 text-sky-400 border border-sky-500/50 shadow-sm'
                  : 'bg-slate-800/30 text-slate-400 hover:text-slate-200 border border-slate-800'
              }`}
            >
              <FileCode className="w-3.5 h-3.5" />
              <span>{art.className}.java</span>
              <span className={`w-2 h-2 rounded-full ${
                art.compileStatus === 'SUCCESS' ? 'bg-emerald-400' : art.compileStatus === 'FAILED' ? 'bg-rose-400' : 'bg-slate-500'
              }`} />
            </button>
          ))}
        </div>
      )}

      {/* Code Display */}
      {currentArtifact ? (
        <div className="rounded-2xl border border-slate-800 bg-slate-950 overflow-hidden shadow-2xl">
          <div className="px-4 py-3 bg-slate-900/90 border-b border-slate-800 flex items-center justify-between text-xs">
            <div className="flex items-center space-x-2">
              <span className="font-mono text-slate-200">{currentArtifact.className}.java</span>
              <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                currentArtifact.compileStatus === 'SUCCESS'
                  ? 'bg-emerald-950 text-emerald-300 border border-emerald-800'
                  : 'bg-slate-800 text-slate-400'
              }`}>
                {currentArtifact.compileStatus || 'GENERATED'}
              </span>
            </div>
            <span className="text-slate-500 font-mono text-[11px] truncate max-w-sm hidden md:inline">
              {currentArtifact.filePath}
            </span>
          </div>

          <pre className="p-5 text-xs font-mono text-slate-200 overflow-x-auto leading-relaxed max-h-[650px]">
            <code>{currentArtifact.testCode}</code>
          </pre>
        </div>
      ) : (
        <div className="p-8 text-center text-slate-500 text-xs">No test artifacts for this iteration.</div>
      )}
    </div>
  );
}
