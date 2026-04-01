import React, { useState } from 'react';

function formatDate(dateStr) {
  return dateStr;
}

function formatAmount(amount) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(amount);
}

function ResultsTable({ matched, unmatchedBank, unmatchedInternal }) {
  const [activeTab, setActiveTab] = useState('all');

  const tabs = [
    { id: 'all', label: `All (${matched.length + unmatchedBank.length + unmatchedInternal.length})` },
    { id: 'matched', label: `Matched (${matched.length})` },
    { id: 'unmatched', label: `Unmatched (${unmatchedBank.length + unmatchedInternal.length})` },
  ];

  return (
    <div className="results-container">
      <h2 className="section-title">Transaction Results</h2>

      <div className="tab-bar">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            className={`tab-btn ${activeTab === tab.id ? 'tab-btn--active' : ''}`}
            onClick={() => setActiveTab(tab.id)}
          >
            {tab.label}
          </button>
        ))}
      </div>

      <div className="table-wrapper">
        <table className="results-table">
          <thead>
            <tr>
              <th>Status</th>
              <th>Source</th>
              <th>Date</th>
              <th>Description</th>
              <th>Amount</th>
              <th>Type</th>
              <th>Match Note</th>
            </tr>
          </thead>
          <tbody>
            {(activeTab === 'all' || activeTab === 'matched') && matched.map((pair, idx) => (
              <React.Fragment key={`matched-${idx}`}>
                <tr className="row-matched">
                  <td><span className="badge badge--matched">Matched</span></td>
                  <td><span className="source-badge source-bank">BANK</span></td>
                  <td>{formatDate(pair.bankTransaction.date)}</td>
                  <td>{pair.bankTransaction.description}</td>
                  <td className="amount">{formatAmount(pair.bankTransaction.amount)}</td>
                  <td><span className={`type-badge type-${pair.bankTransaction.type.toLowerCase()}`}>{pair.bankTransaction.type}</span></td>
                  <td className="match-note">{pair.matchNote}</td>
                </tr>
                <tr className="row-matched row-matched--internal">
                  <td></td>
                  <td><span className="source-badge source-internal">INTERNAL</span></td>
                  <td>{formatDate(pair.internalTransaction.date)}</td>
                  <td>{pair.internalTransaction.description}</td>
                  <td className="amount">{formatAmount(pair.internalTransaction.amount)}</td>
                  <td><span className={`type-badge type-${pair.internalTransaction.type.toLowerCase()}`}>{pair.internalTransaction.type}</span></td>
                  <td></td>
                </tr>
              </React.Fragment>
            ))}

            {(activeTab === 'all' || activeTab === 'unmatched') && unmatchedBank.map((t, idx) => (
              <tr key={`unmatched-bank-${idx}`} className="row-unmatched">
                <td><span className="badge badge--unmatched">Unmatched</span></td>
                <td><span className="source-badge source-bank">BANK</span></td>
                <td>{formatDate(t.date)}</td>
                <td>{t.description}</td>
                <td className="amount">{formatAmount(t.amount)}</td>
                <td><span className={`type-badge type-${t.type.toLowerCase()}`}>{t.type}</span></td>
                <td className="reason">No matching internal record</td>
              </tr>
            ))}

            {(activeTab === 'all' || activeTab === 'unmatched') && unmatchedInternal.map((t, idx) => (
              <tr key={`unmatched-internal-${idx}`} className="row-unmatched">
                <td><span className="badge badge--unmatched">Unmatched</span></td>
                <td><span className="source-badge source-internal">INTERNAL</span></td>
                <td>{formatDate(t.date)}</td>
                <td>{t.description}</td>
                <td className="amount">{formatAmount(t.amount)}</td>
                <td><span className={`type-badge type-${t.type.toLowerCase()}`}>{t.type}</span></td>
                <td className="reason">No matching bank transaction</td>
              </tr>
            ))}

            {matched.length === 0 && unmatchedBank.length === 0 && unmatchedInternal.length === 0 && (
              <tr>
                <td colSpan="7" className="empty-state">No transactions to display.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export default ResultsTable;
