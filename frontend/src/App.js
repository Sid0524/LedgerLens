import React, { useState } from 'react';
import './App.css';
import FileUpload from './components/FileUpload';
import HealthScore from './components/HealthScore';
import ResultsTable from './components/ResultsTable';

const API_BASE = 'http://localhost:8080/api/reconcile';

function App() {
  const [bankFile, setBankFile] = useState(null);
  const [internalFile, setInternalFile] = useState(null);
  const [results, setResults] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const handleReconcile = async () => {
    if (!bankFile || !internalFile) {
      setError('Please select both a bank statement and internal records CSV file.');
      return;
    }

    setLoading(true);
    setError(null);
    setResults(null);

    try {
      const formData = new FormData();
      formData.append('bankFile', bankFile);
      formData.append('internalFile', internalFile);

      const response = await fetch(API_BASE, {
        method: 'POST',
        body: formData,
      });

      if (!response.ok) {
        const text = await response.text();
        throw new Error(text || 'Reconciliation failed. Please check your files and try again.');
      }

      const data = await response.json();
      setResults(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleExport = () => {
    if (results?.sessionId) {
      window.open(`${API_BASE}/export/${results.sessionId}`, '_blank');
    }
  };

  const handleReset = () => {
    setBankFile(null);
    setInternalFile(null);
    setResults(null);
    setError(null);
  };

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-content">
          <div className="logo">
            <span className="logo-icon">&#9670;</span>
            <span className="logo-text">LedgerLens</span>
          </div>
          <p className="header-subtitle">Smart Bank Reconciliation Engine</p>
        </div>
      </header>

      <main className="app-main">
        <section className="upload-section">
          <h2 className="section-title">Upload CSV Files</h2>
          <div className="upload-grid">
            <FileUpload
              label="Bank Statement"
              onFileSelect={setBankFile}
              selectedFile={bankFile}
            />
            <FileUpload
              label="Internal Records"
              onFileSelect={setInternalFile}
              selectedFile={internalFile}
            />
          </div>

          {error && (
            <div className="error-banner" role="alert">
              <span className="error-icon">&#9888;</span> {error}
            </div>
          )}

          <div className="action-bar">
            <button
              className="btn btn-primary"
              onClick={handleReconcile}
              disabled={loading || !bankFile || !internalFile}
            >
              {loading ? (
                <>
                  <span className="spinner"></span> Running Reconciliation...
                </>
              ) : (
                'Run Reconciliation'
              )}
            </button>

            {results && (
              <>
                <button className="btn btn-secondary" onClick={handleExport}>
                  Export Mismatch Report
                </button>
                <button className="btn btn-ghost" onClick={handleReset}>
                  Start Over
                </button>
              </>
            )}
          </div>
        </section>

        {results && (
          <>
            <HealthScore
              score={results.healthScore}
              totalBank={results.totalBank}
              totalInternal={results.totalInternal}
              totalMatched={results.totalMatched}
            />

            <ResultsTable
              matched={results.matchedTransactions || []}
              unmatchedBank={results.unmatchedBank || []}
              unmatchedInternal={results.unmatchedInternal || []}
            />
          </>
        )}
      </main>

      <footer className="app-footer">
        <p>LedgerLens &mdash; Smart Bank Reconciliation Engine</p>
      </footer>
    </div>
  );
}

export default App;
