import React, { useState } from 'react';
import { Cpu, GitBranch, AlertOctagon, Target, Code, CheckCircle, ChevronRight, FileCode } from 'lucide-react';

export default function AnalysisView({ analysisResult }) {
  const [selectedClassIndex, setSelectedClassIndex] = useState(0);
  const [selectedMethodIndex, setSelectedMethodIndex] = useState(0);

  if (!analysisResult || !analysisResult.classes || analysisResult.classes.length === 0) {
    return (
      <div className="p-12 text-center border border-slate-800 rounded-2xl bg-slate-900/40">
        <Cpu className="w-12 h-12 text-slate-600 mx-auto mb-3" />
        <h3 className="text-base font-semibold text-slate-300">No static analysis data available</h3>
        <p className="text-xs text-slate-500 mt-1">Run JavaParser static analysis to inspect classes and AST structure.</p>
      </div>
    );
  }

  const selectedClass = analysisResult.classes[selectedClassIndex] || analysisResult.classes[0];
  const selectedMethod = selectedClass?.methods[selectedMethodIndex] || selectedClass?.methods[0];

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Metric Cards Banner */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-4">
        <div className="p-4 rounded-2xl bg-slate-800/40 border border-slate-800">
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Discovered Classes</span>
          <div className="text-2xl font-black text-white mt-1">{analysisResult.totalClasses}</div>
        </div>
        <div className="p-4 rounded-2xl bg-slate-800/40 border border-slate-800">
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Analyzed Methods</span>
          <div className="text-2xl font-black text-sky-400 mt-1">{analysisResult.totalMethods}</div>
        </div>
        <div className="p-4 rounded-2xl bg-slate-800/40 border border-slate-800">
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Decision Branches</span>
          <div className="text-2xl font-black text-indigo-400 mt-1">{analysisResult.totalBranches}</div>
        </div>
        <div className="p-4 rounded-2xl bg-slate-800/40 border border-slate-800">
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Boundary Targets</span>
          <div className="text-2xl font-black text-amber-400 mt-1">{analysisResult.totalBoundaryClues}</div>
        </div>
      </div>

      {/* Class Selector Bar */}
      <div className="flex items-center space-x-2 overflow-x-auto pb-2 border-b border-slate-800">
        {analysisResult.classes.map((cls, idx) => (
          <button
            key={idx}
            onClick={() => {
              setSelectedClassIndex(idx);
              setSelectedMethodIndex(0);
            }}
            className={`px-4 py-2 rounded-xl text-xs font-semibold flex items-center space-x-2 shrink-0 transition-all ${
              selectedClassIndex === idx
                ? 'bg-sky-500/20 text-sky-300 border border-sky-500/40 shadow-sm'
                : 'bg-slate-800/40 text-slate-400 hover:text-slate-200 border border-slate-800'
            }`}
          >
            <FileCode className="w-3.5 h-3.5" />
            <span>{cls.className}.java</span>
            <span className="px-1.5 py-0.5 rounded-full text-[10px] bg-slate-900 text-slate-400">
              {cls.methods.length} methods
            </span>
          </button>
        ))}
      </div>

      {/* Main Analysis Master-Detail Layout */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        {/* Method List (Left) */}
        <div className="lg:col-span-4 space-y-2">
          <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider px-1">
            Methods in {selectedClass.className}
          </h4>
          <div className="space-y-1.5 max-h-[600px] overflow-y-auto pr-1">
            {selectedClass.methods.map((method, mIdx) => (
              <div
                key={mIdx}
                onClick={() => setSelectedMethodIndex(mIdx)}
                className={`p-3 rounded-xl border text-left cursor-pointer transition-all ${
                  selectedMethodIndex === mIdx
                    ? 'bg-slate-800 border-sky-500/60 shadow-md'
                    : 'bg-slate-800/30 hover:bg-slate-800/60 border-slate-800 text-slate-400'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-semibold text-xs text-white truncate">{method.methodName}()</span>
                  <span className="text-[10px] px-2 py-0.5 rounded-full bg-slate-900 text-indigo-400 font-mono font-bold">
                    CC: {method.cyclomaticComplexity}
                  </span>
                </div>
                <div className="text-[11px] text-slate-400 font-mono mt-1 truncate">
                  {method.returnType} ({method.parameters.length} params)
                </div>
                <div className="mt-2 flex items-center space-x-3 text-[10px] text-slate-400">
                  <span className="flex items-center space-x-1">
                    <GitBranch className="w-3 h-3 text-sky-400" />
                    <span>{method.branches.length} branches</span>
                  </span>
                  <span className="flex items-center space-x-1">
                    <Target className="w-3 h-3 text-amber-400" />
                    <span>{method.boundaryClues.length} bounds</span>
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Method AST Deep-Dive (Right) */}
        <div className="lg:col-span-8 space-y-5">
          {selectedMethod ? (
            <>
              {/* Method Header */}
              <div className="p-4 rounded-2xl bg-slate-800/50 border border-slate-700/80 space-y-2">
                <div className="flex items-center justify-between">
                  <h3 className="text-base font-bold text-white font-mono">
                    {selectedMethod.methodName}()
                  </h3>
                  <div className="flex items-center space-x-2">
                    <span className="text-xs px-2.5 py-1 rounded-lg bg-sky-950 text-sky-400 border border-sky-800 font-mono">
                      Cyclomatic Complexity: {selectedMethod.cyclomaticComplexity}
                    </span>
                  </div>
                </div>
                <div className="text-xs font-mono text-slate-300 bg-slate-900/80 px-3 py-1.5 rounded-lg border border-slate-800 truncate">
                  {selectedMethod.signature}
                </div>
              </div>

              {/* Static Analysis Findings Breakdown */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {/* Branches */}
                <div className="p-4 rounded-2xl bg-slate-800/30 border border-slate-800 space-y-3">
                  <div className="flex items-center space-x-2 text-xs font-bold text-sky-400 uppercase tracking-wider">
                    <GitBranch className="w-4 h-4" />
                    <span>Extracted Decision Branches ({selectedMethod.branches.length})</span>
                  </div>
                  {selectedMethod.branches.length === 0 ? (
                    <div className="text-xs text-slate-500 italic">No conditional branches in this method.</div>
                  ) : (
                    <div className="space-y-2">
                      {selectedMethod.branches.map((b, i) => (
                        <div key={i} className="p-2.5 rounded-lg bg-slate-900 border border-slate-800 text-xs">
                          <div className="flex items-center justify-between text-[11px] text-slate-400 mb-1">
                            <span className="font-semibold text-sky-300 font-mono">[{b.type}]</span>
                            <span>Line {b.lineNumber}</span>
                          </div>
                          <code className="text-slate-200 text-xs break-all">{b.condition}</code>
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                {/* Boundary Clues */}
                <div className="p-4 rounded-2xl bg-slate-800/30 border border-slate-800 space-y-3">
                  <div className="flex items-center space-x-2 text-xs font-bold text-amber-400 uppercase tracking-wider">
                    <Target className="w-4 h-4" />
                    <span>Identified Boundary Clues ({selectedMethod.boundaryClues.length})</span>
                  </div>
                  {selectedMethod.boundaryClues.length === 0 ? (
                    <div className="text-xs text-slate-500 italic">No relational boundary checks detected.</div>
                  ) : (
                    <div className="space-y-2">
                      {selectedMethod.boundaryClues.map((c, i) => (
                        <div key={i} className="p-2.5 rounded-lg bg-slate-900 border border-slate-800 text-xs">
                          <div className="flex items-center justify-between text-[11px] text-slate-400 mb-1">
                            <span className="font-semibold text-amber-300 font-mono">Operator: {c.operator}</span>
                            <span>Line {c.lineNumber}</span>
                          </div>
                          <div className="text-slate-200 font-mono text-xs">{c.expression}</div>
                          <div className="text-[11px] text-slate-400 mt-1">Hint: {c.suggestedTestTarget}</div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>

              {/* Exceptions & Loops */}
              <div className="p-4 rounded-2xl bg-slate-800/30 border border-slate-800 space-y-3">
                <div className="flex items-center space-x-2 text-xs font-bold text-rose-400 uppercase tracking-wider">
                  <AlertOctagon className="w-4 h-4" />
                  <span>Exception & Loop Patterns</span>
                </div>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-xs">
                  <div>
                    <span className="text-slate-400 block mb-1 font-semibold">Exceptions Thrown/Caught:</span>
                    {selectedMethod.exceptions.length === 0 ? (
                      <span className="text-slate-500 italic">None explicit</span>
                    ) : (
                      <div className="space-y-1">
                        {selectedMethod.exceptions.map((ex, i) => (
                          <div key={i} className="p-1.5 rounded bg-slate-900 text-rose-300 font-mono text-[11px]">
                            {ex}
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                  <div>
                    <span className="text-slate-400 block mb-1 font-semibold">Loops Detected:</span>
                    {selectedMethod.loops.length === 0 ? (
                      <span className="text-slate-500 italic">No loops</span>
                    ) : (
                      <div className="space-y-1">
                        {selectedMethod.loops.map((loop, i) => (
                          <div key={i} className="p-1.5 rounded bg-slate-900 text-indigo-300 font-mono text-[11px]">
                            {loop}
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              </div>

              {/* Source Code View */}
              <div className="rounded-2xl border border-slate-800 bg-slate-950 overflow-hidden">
                <div className="px-4 py-2.5 bg-slate-900/80 border-b border-slate-800 flex items-center justify-between text-xs text-slate-400">
                  <span className="font-mono">AST Extracted Method Source</span>
                  <Code className="w-4 h-4 text-slate-500" />
                </div>
                <pre className="p-4 text-xs font-mono text-slate-300 overflow-x-auto leading-relaxed">
                  <code>{selectedMethod.sourceCode}</code>
                </pre>
              </div>
            </>
          ) : (
            <div className="p-8 text-center text-slate-500">Select a method to inspect its AST properties.</div>
          )}
        </div>
      </div>
    </div>
  );
}
