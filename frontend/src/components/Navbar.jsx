import React, { useState, useEffect } from 'react';
import { Cpu, Settings, BookOpen, Layers, CheckCircle2, AlertCircle, RefreshCw } from 'lucide-react';
import { checkBackendHealth } from '../services/api';

export default function Navbar({ onOpenSettings, currentTab, setCurrentTab, activeProject }) {
  const [backendOnline, setBackendOnline] = useState(null);

  useEffect(() => {
    checkHealth();
    const interval = setInterval(checkHealth, 5000);
    return () => clearInterval(interval);
  }, []);

  const checkHealth = async () => {
    const isOnline = await checkBackendHealth();
    setBackendOnline(isOnline);
  };

  return (
    <header className="border-b border-slate-800 bg-slate-900/80 backdrop-blur sticky top-0 z-40">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        <div className="flex items-center space-x-3 cursor-pointer" onClick={() => setCurrentTab('dashboard')}>
          <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-sky-500 to-indigo-600 flex items-center justify-center shadow-lg shadow-sky-500/20">
            <Cpu className="w-6 h-6 text-white" />
          </div>
          <div>
            <span className="font-bold text-lg tracking-tight bg-gradient-to-r from-white via-slate-200 to-sky-400 bg-clip-text text-transparent">
              HybridTestGen
            </span>
            <span className="ml-2 text-xs font-semibold px-2 py-0.5 rounded-full bg-sky-950 text-sky-400 border border-sky-800/60">
              AST + AI
            </span>
            <p className="text-[11px] text-slate-400 font-normal leading-tight hidden sm:block">
              Static Analysis Guided Automated Test Generator
            </p>
          </div>
        </div>

        {/* Backend Status Badge */}
        <div className="flex items-center space-x-2">
          {backendOnline === true ? (
            <div className="flex items-center space-x-1.5 px-3 py-1 rounded-full bg-emerald-950/80 border border-emerald-800/60 text-emerald-400 text-xs font-semibold">
              <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
              <span>Backend Connected (:8080)</span>
            </div>
          ) : backendOnline === false ? (
            <div className="flex items-center space-x-1.5 px-3 py-1 rounded-full bg-rose-950/80 border border-rose-800/60 text-rose-400 text-xs font-semibold" title="Spring Boot backend on port 8080 is not running. Please run .\start-backend.ps1">
              <span className="w-2 h-2 rounded-full bg-rose-500" />
              <span>Backend Offline (:8080)</span>
            </div>
          ) : (
            <div className="flex items-center space-x-1.5 px-3 py-1 rounded-full bg-slate-800 text-slate-400 text-xs">
              <RefreshCw className="w-3 h-3 animate-spin" />
              <span>Connecting...</span>
            </div>
          )}
        </div>

        {activeProject && (
          <div className="hidden md:flex items-center space-x-2 text-xs bg-slate-800/80 border border-slate-700/60 px-3 py-1.5 rounded-lg">
            <span className="text-slate-400">Active:</span>
            <span className="font-semibold text-sky-400">{activeProject.name}</span>
            <span className="text-slate-500">|</span>
            <span className="text-slate-300">Tool: {activeProject.buildTool || 'MAVEN'}</span>
            <span className="text-slate-500">|</span>
            <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-indigo-950 text-indigo-300 border border-indigo-800/50">
              {activeProject.status}
            </span>
          </div>
        )}

        <div className="flex items-center space-x-3">
          <button
            onClick={onOpenSettings}
            className="flex items-center space-x-2 px-3 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 border border-slate-700 text-sm font-medium text-slate-200 transition-colors shadow-sm"
            title="Configure LLM & API Keys"
          >
            <Settings className="w-4 h-4 text-sky-400" />
            <span className="hidden sm:inline">LLM Settings</span>
          </button>
        </div>
      </div>
    </header>
  );
}
