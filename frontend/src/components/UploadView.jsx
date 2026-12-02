import React, { useState } from 'react';
import { Upload, FileCode, CheckCircle2, AlertTriangle, ArrowRight, Loader2, FolderArchive } from 'lucide-react';
import { uploadProject, validateProject } from '../services/api';

export default function UploadView({ onProjectCreated, onCancel }) {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [validationResult, setValidationResult] = useState(null);
  const [error, setError] = useState(null);

  const handleFileChange = (e) => {
    if (e.target.files && e.target.files[0]) {
      setFile(e.target.files[0]);
      setError(null);
    }
  };

  const handleUploadAndValidate = async () => {
    if (!file) {
      setError('Please select a ZIP file to upload.');
      return;
    }

    setUploading(true);
    setError(null);
    try {
      // 1. Upload ZIP
      const project = await uploadProject(file);
      // 2. Validate Project
      const validation = await validateProject(project.id);
      setValidationResult(validation);
      onProjectCreated(project);
    } catch (err) {
      setError(err.message || 'Failed to upload and validate project.');
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6 animate-fade-in">
      <div className="flex items-center justify-between pb-4 border-b border-slate-800">
        <div>
          <h2 className="text-2xl font-bold text-white tracking-tight">Upload Java Project</h2>
          <p className="text-xs text-slate-400 mt-1">
            Accepts a ZIP archive containing Java sources and Maven <code>pom.xml</code> or Gradle build descriptor.
          </p>
        </div>
        <button
          onClick={onCancel}
          className="text-xs text-slate-400 hover:text-white px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700"
        >
          Back to Dashboard
        </button>
      </div>

      {error && (
        <div className="p-4 rounded-xl bg-rose-950/60 border border-rose-800 text-rose-300 text-sm flex items-start space-x-3">
          <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5 text-rose-400" />
          <div>{error}</div>
        </div>
      )}

      {/* Upload Zone */}
      <div className="border-2 border-dashed border-slate-700/80 hover:border-sky-500/80 rounded-2xl p-10 bg-slate-800/20 text-center transition-colors">
        <FolderArchive className="w-14 h-14 text-sky-400 mx-auto mb-4" />
        <h3 className="text-base font-semibold text-white">Select Java Project ZIP</h3>
        <p className="text-xs text-slate-400 mt-1 max-w-md mx-auto">
          Ensure your ZIP has a standard directory structure: <code>src/main/java</code> and <code>pom.xml</code>.
        </p>

        <div className="mt-6 flex justify-center">
          <label className="cursor-pointer px-5 py-2.5 rounded-xl bg-slate-800 hover:bg-slate-700 border border-slate-600 text-sm font-semibold text-slate-200 transition-colors shadow-sm">
            <span>Browse Computer</span>
            <input
              type="file"
              accept=".zip"
              className="hidden"
              onChange={handleFileChange}
            />
          </label>
        </div>

        {file && (
          <div className="mt-4 inline-flex items-center space-x-2 px-4 py-2 rounded-lg bg-slate-800 border border-slate-700 text-xs text-slate-200">
            <FileCode className="w-4 h-4 text-sky-400" />
            <span className="font-semibold">{file.name}</span>
            <span className="text-slate-400">({(file.size / (1024 * 1024)).toFixed(2)} MB)</span>
          </div>
        )}
      </div>

      <div className="flex justify-end">
        <button
          onClick={handleUploadAndValidate}
          disabled={!file || uploading}
          className="flex items-center space-x-2 px-6 py-3 rounded-xl bg-gradient-to-r from-sky-500 to-indigo-600 hover:from-sky-400 hover:to-indigo-500 text-white font-semibold text-sm shadow-lg shadow-sky-500/20 disabled:opacity-50 transition-all"
        >
          {uploading ? (
            <>
              <Loader2 className="w-4 h-4 animate-spin" />
              <span>Extracting & Validating...</span>
            </>
          ) : (
            <>
              <span>Upload & Validate Project</span>
              <ArrowRight className="w-4 h-4" />
            </>
          )}
        </button>
      </div>

      {/* Validation Result Display */}
      {validationResult && (
        <div className="p-6 rounded-2xl bg-slate-800/60 border border-slate-700 space-y-4">
          <div className="flex items-center space-x-2">
            {validationResult.valid ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-400" />
            ) : (
              <AlertTriangle className="w-5 h-5 text-amber-400" />
            )}
            <h4 className="font-bold text-base text-white">
              Validation Result: {validationResult.valid ? 'Project Structure Valid' : 'Validation Failed'}
            </h4>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
            <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
              <span className="text-slate-400 block">Build Descriptor</span>
              <span className="font-bold text-white mt-1 block">
                {validationResult.hasPomXml ? 'pom.xml (Maven)' : validationResult.hasGradle ? 'build.gradle' : 'None'}
              </span>
            </div>
            <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
              <span className="text-slate-400 block">Source Root</span>
              <span className="font-bold text-white mt-1 block">
                {validationResult.hasSourceDirectory ? 'src/main/java (Found)' : 'Missing'}
              </span>
            </div>
            <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
              <span className="text-slate-400 block">Java Files</span>
              <span className="font-bold text-sky-400 mt-1 block">
                {validationResult.javaFileCount} Source Files
              </span>
            </div>
            <div className="p-3 rounded-lg bg-slate-900 border border-slate-800">
              <span className="text-slate-400 block">Java Target</span>
              <span className="font-bold text-white mt-1 block">
                Java {validationResult.javaVersion || '17'}
              </span>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
