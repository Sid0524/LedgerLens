import React from 'react';

function HealthScore({ score, totalBank, totalInternal, totalMatched }) {
  const getColor = () => {
    if (score > 90) return '#22c55e';
    if (score >= 60) return '#f59e0b';
    return '#ef4444';
  };

  const getLabel = () => {
    if (score > 90) return 'Excellent';
    if (score >= 60) return 'Needs Attention';
    return 'Poor';
  };

  const color = getColor();
  const circumference = 2 * Math.PI * 54;
  const dashOffset = circumference - (score / 100) * circumference;

  return (
    <div className="health-score-container">
      <h2 className="section-title">Reconciliation Health Score</h2>
      <div className="health-score-content">
        <div className="score-circle-wrapper">
          <svg width="140" height="140" viewBox="0 0 120 120">
            <circle cx="60" cy="60" r="54" fill="none" stroke="#e2e8f0" strokeWidth="10" />
            <circle
              cx="60"
              cy="60"
              r="54"
              fill="none"
              stroke={color}
              strokeWidth="10"
              strokeDasharray={circumference}
              strokeDashoffset={dashOffset}
              strokeLinecap="round"
              transform="rotate(-90 60 60)"
              style={{ transition: 'stroke-dashoffset 0.8s ease' }}
            />
          </svg>
          <div className="score-text" style={{ color }}>
            <span className="score-number">{score.toFixed(1)}%</span>
            <span className="score-label" style={{ color }}>{getLabel()}</span>
          </div>
        </div>

        <div className="score-stats">
          <div className="stat-item">
            <span className="stat-value">{totalBank}</span>
            <span className="stat-label">Bank Transactions</span>
          </div>
          <div className="stat-item">
            <span className="stat-value">{totalInternal}</span>
            <span className="stat-label">Internal Records</span>
          </div>
          <div className="stat-item stat-matched">
            <span className="stat-value" style={{ color: '#22c55e' }}>{totalMatched}</span>
            <span className="stat-label">Matched</span>
          </div>
          <div className="stat-item stat-unmatched">
            <span className="stat-value" style={{ color: '#ef4444' }}>
              {totalBank + totalInternal - totalMatched * 2}
            </span>
            <span className="stat-label">Unmatched</span>
          </div>
        </div>
      </div>
    </div>
  );
}

export default HealthScore;
