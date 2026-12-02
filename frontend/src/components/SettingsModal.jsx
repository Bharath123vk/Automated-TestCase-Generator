import React, { useState, useEffect } from 'react';
import { X, Sparkles, Key, Server, Check, Info } from 'lucide-react';
import { getLlmSettings, updateLlmSettings } from '../services/api';

export default function SettingsModal({ isOpen, onClose }) {
  const [provider, setProvider] = useState('RULE_BASED');
  const [modelName, setModelName] = useState('gpt-4o');
  const [apiKey, setApiKey] = useState('');
  const [endpoint, setEndpoint] = useState('');
  const [temperature, setTemperature] = useState(0.2);
  const [saving, setSaving] = useState(false);
  const [savedSuccess, setSavedSuccess] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (isOpen) {
      loadSettings();
    }
  }, [isOpen]);

  const loadSettings = async () => {
    try {
      const data = await getLlmSettings();
      setProvider(data.provider || 'RULE_BASED');
      setModelName(data.modelName || 'gpt-4o');
      setApiKey(data.apiKey || '');
      setEndpoint(data.endpoint || '');
      setTemperature(data.temperature ?? 0.2);
    } catch (e) {
      console.warn('Could not load settings', e);
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError(null);
    try {
      await updateLlmSettings({
        provider,
        modelName,
        apiKey,
        endpoint,
        temperature: parseFloat(temperature),
      });
      setSavedSuccess(true);
      setTimeout(() => {
        setSavedSuccess(false);
        onClose();
      }, 1200);
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70 backdrop-blur-sm animate-fade-in">
      <div className="bg-slate-900 border border-slate-700/80 rounded-2xl max-w-lg w-full shadow-2xl overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-800 bg-slate-800/40">
          <div className="flex items-center space-x-2.5">
            <Sparkles className="w-5 h-5 text-sky-400" />
            <h3 className="font-semibold text-lg text-white">AI / LLM Configuration</h3>
          </div>
          <button
            onClick={onClose}
            className="p-1 rounded-lg text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSave} className="p-6 space-y-5">
          {error && (
            <div className="p-3 rounded-lg bg-rose-950/60 border border-rose-800 text-rose-300 text-xs">
              {error}
            </div>
          )}

          {/* Provider Selection */}
          <div>
            <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-2">
              LLM Provider
            </label>
            <div className="grid grid-cols-2 gap-2">
              {[
                { id: 'RULE_BASED', label: 'AST Intelligent Synthesizer', sub: 'Zero API Key required' },
                { id: 'OPENAI', label: 'OpenAI', sub: 'GPT-4o / GPT-4o-mini' },
                { id: 'GEMINI', label: 'Google Gemini', sub: 'Gemini 1.5 / 2.0 Flash' },
                { id: 'ANTHROPIC', label: 'Anthropic', sub: 'Claude 3.5 Sonnet' },
                { id: 'OLLAMA', label: 'Local Ollama', sub: 'e.g. llama3 / deepseek' },
                { id: 'CUSTOM', label: 'Custom API Endpoint', sub: 'OpenAI-compatible' },
              ].map((item) => (
                <button
                  type="button"
                  key={item.id}
                  onClick={() => {
                    setProvider(item.id);
                    if (item.id === 'GEMINI') setModelName('gemini-1.5-flash');
                    else if (item.id === 'ANTHROPIC') setModelName('claude-3-5-sonnet-20241022');
                    else if (item.id === 'OPENAI') setModelName('gpt-4o');
                    else if (item.id === 'OLLAMA') {
                      setModelName('llama3');
                      setEndpoint('http://localhost:11434/v1/chat/completions');
                    }
                  }}
                  className={`p-3 rounded-xl border text-left transition-all ${
                    provider === item.id
                      ? 'bg-sky-950/70 border-sky-500 text-white shadow-md shadow-sky-950'
                      : 'bg-slate-800/40 border-slate-700/60 text-slate-300 hover:border-slate-600'
                  }`}
                >
                  <div className="font-semibold text-xs">{item.label}</div>
                  <div className="text-[10px] text-slate-400 mt-0.5">{item.sub}</div>
                </button>
              ))}
            </div>
          </div>

          {/* Provider details notice */}
          {provider === 'RULE_BASED' ? (
            <div className="flex items-start space-x-2.5 p-3 rounded-xl bg-slate-800/60 border border-slate-700/60 text-slate-300 text-xs">
              <Info className="w-4 h-4 text-sky-400 shrink-0 mt-0.5" />
              <div>
                <strong>AST Intelligent Synthesizer:</strong> Uses deterministic static analysis findings (branches, boundary clues, loops, and exceptions extracted by JavaParser) to automatically synthesize valid, compiling JUnit 5 test classes without requiring any external cloud API credentials.
              </div>
            </div>
          ) : (
            <div className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                  Model Name
                </label>
                <input
                  type="text"
                  value={modelName}
                  onChange={(e) => setModelName(e.target.value)}
                  placeholder="e.g. gpt-4o, gemini-1.5-pro, claude-3-5-sonnet-20241022"
                  className="w-full px-3.5 py-2.5 rounded-lg bg-slate-800/80 border border-slate-700 text-sm text-white focus:outline-none focus:border-sky-500 transition-colors"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                  API Key
                </label>
                <div className="relative">
                  <Key className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
                  <input
                    type="password"
                    value={apiKey}
                    onChange={(e) => setApiKey(e.target.value)}
                    placeholder="Enter your API key here"
                    className="w-full pl-9 pr-3.5 py-2.5 rounded-lg bg-slate-800/80 border border-slate-700 text-sm text-white focus:outline-none focus:border-sky-500 transition-colors"
                  />
                </div>
                <p className="text-[11px] text-slate-400 mt-1">
                  API keys are stored safely in backend session/configuration and never exposed to the frontend.
                </p>
              </div>

              {(provider === 'OLLAMA' || provider === 'CUSTOM') && (
                <div>
                  <label className="block text-xs font-semibold text-slate-300 uppercase tracking-wider mb-1.5">
                    Endpoint URL
                  </label>
                  <div className="relative">
                    <Server className="w-4 h-4 text-slate-400 absolute left-3 top-3" />
                    <input
                      type="text"
                      value={endpoint}
                      onChange={(e) => setEndpoint(e.target.value)}
                      placeholder="http://localhost:11434/v1/chat/completions"
                      className="w-full pl-9 pr-3.5 py-2.5 rounded-lg bg-slate-800/80 border border-slate-700 text-sm text-white focus:outline-none focus:border-sky-500 transition-colors"
                    />
                  </div>
                </div>
              )}
            </div>
          )}

          <div className="pt-2 flex items-center justify-end space-x-3 border-t border-slate-800">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 rounded-lg text-sm font-medium text-slate-300 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving}
              className="flex items-center space-x-2 px-5 py-2 rounded-lg bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white font-medium text-sm shadow-md shadow-sky-500/20 disabled:opacity-50 transition-all"
            >
              {savedSuccess ? (
                <>
                  <Check className="w-4 h-4 text-emerald-300" />
                  <span>Saved!</span>
                </>
              ) : (
                <span>{saving ? 'Saving...' : 'Save Settings'}</span>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
