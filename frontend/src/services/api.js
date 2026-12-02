const API_BASE = '/api';

async function handleResponse(res, defaultErrorMsg) {
  if (!res.ok) {
    let errorDetail = defaultErrorMsg;
    try {
      const text = await res.text();
      if (text.includes('ECONNREFUSED') || text.includes('http proxy error') || res.status === 500) {
        throw new Error('Backend server (http://localhost:8080) is offline or unreachable. Please start the Spring Boot backend in your terminal using .\\start-backend.ps1');
      }
      try {
        const json = JSON.parse(text);
        errorDetail = json.message || json.error || defaultErrorMsg;
      } catch {
        if (text && text.length < 200) errorDetail = text;
      }
    } catch (e) {
      if (e.message.includes('Backend server')) throw e;
    }
    throw new Error(errorDetail);
  }
  return res.json();
}

export async function checkBackendHealth() {
  try {
    const res = await fetch(`${API_BASE}/projects`);
    return res.ok;
  } catch {
    return false;
  }
}

export async function getProjects() {
  try {
    const res = await fetch(`${API_BASE}/projects`);
    return await handleResponse(res, 'Failed to fetch projects');
  } catch (err) {
    if (err.message.includes('Failed to fetch') || err.message.includes('NetworkError') || err.message.includes('ECONNREFUSED')) {
      throw new Error('Backend server (http://localhost:8080) is offline. Please start the Spring Boot backend in your terminal using .\\start-backend.ps1');
    }
    throw err;
  }
}

export async function getProject(id) {
  const res = await fetch(`${API_BASE}/projects/${id}`);
  return handleResponse(res, 'Failed to fetch project');
}

export async function uploadProject(file) {
  try {
    const formData = new FormData();
    formData.append('file', file);
    const res = await fetch(`${API_BASE}/projects`, {
      method: 'POST',
      body: formData,
    });
    return await handleResponse(res, 'Failed to upload project. Ensure backend is running and PostgreSQL database is connected.');
  } catch (err) {
    if (err.message.includes('Failed to fetch') || err.message.includes('ECONNREFUSED')) {
      throw new Error('Backend server (http://localhost:8080) is offline. Please start the Spring Boot backend in your terminal using .\\start-backend.ps1');
    }
    throw err;
  }
}

export async function loadSampleProject() {
  const res = await fetch(`${API_BASE}/projects/sample`, {
    method: 'POST',
  });
  return handleResponse(res, 'Failed to load sample project');
}

export async function validateProject(id) {
  const res = await fetch(`${API_BASE}/projects/${id}/validate`, {
    method: 'POST',
  });
  return handleResponse(res, 'Failed to validate project');
}

export async function analyzeProject(id) {
  const res = await fetch(`${API_BASE}/projects/${id}/analyze`, {
    method: 'POST',
  });
  return handleResponse(res, 'Failed to analyze project AST');
}

export async function generateTests(id, iteration = 1) {
  const res = await fetch(`${API_BASE}/projects/${id}/generate?iteration=${iteration}`, {
    method: 'POST',
  });
  return handleResponse(res, 'Failed to generate tests');
}

export async function executeTests(id, generationRunId) {
  const url = generationRunId 
    ? `${API_BASE}/projects/${id}/execute?generationRunId=${generationRunId}`
    : `${API_BASE}/projects/${id}/execute`;
  const res = await fetch(url, { method: 'POST' });
  return handleResponse(res, 'Failed to execute tests');
}

export async function evaluateTests(id, generationRunId) {
  const url = generationRunId 
    ? `${API_BASE}/projects/${id}/evaluate?generationRunId=${generationRunId}`
    : `${API_BASE}/projects/${id}/evaluate`;
  const res = await fetch(url, { method: 'POST' });
  return handleResponse(res, 'Failed to evaluate tests');
}

export async function refineTests(id) {
  const res = await fetch(`${API_BASE}/projects/${id}/refine`, {
    method: 'POST',
  });
  return handleResponse(res, 'Failed to execute refinement cycle');
}

export async function runFullPipeline(id, maxIterations = 2) {
  const res = await fetch(`${API_BASE}/projects/${id}/pipeline?maxIterations=${maxIterations}`, {
    method: 'POST',
  });
  return handleResponse(res, 'Pipeline execution failed');
}

export async function getReport(id) {
  const res = await fetch(`${API_BASE}/projects/${id}/report`);
  return handleResponse(res, 'Failed to fetch evaluation report');
}

export function getDownloadUrl(id) {
  return `${API_BASE}/projects/${id}/download`;
}

export async function getLlmSettings() {
  try {
    const res = await fetch(`${API_BASE}/settings/llm`);
    return await handleResponse(res, 'Failed to fetch LLM settings');
  } catch (err) {
    if (err.message.includes('Failed to fetch') || err.message.includes('ECONNREFUSED')) {
      throw new Error('Backend server (http://localhost:8080) is offline. Please start the Spring Boot backend.');
    }
    throw err;
  }
}

export async function updateLlmSettings(settings) {
  try {
    const res = await fetch(`${API_BASE}/settings/llm`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(settings),
    });
    return await handleResponse(res, 'Failed to update LLM settings');
  } catch (err) {
    if (err.message.includes('Failed to fetch') || err.message.includes('ECONNREFUSED')) {
      throw new Error('Backend server (http://localhost:8080) is offline. Please start the Spring Boot backend.');
    }
    throw err;
  }
}
