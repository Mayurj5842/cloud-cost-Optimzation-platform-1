import React from 'react';

const StatCard = ({ title, value, delta, icon }) => {
  return (
    <div className="cc-stat-card">
      <div className="cc-card-left">
        <div className="cc-card-title">{title}</div>
        <div className="cc-card-value">{value}</div>
      </div>
      <div className="cc-card-right">
        {icon && <div className="cc-card-icon">{icon}</div>}
        {delta && <div className={`cc-card-delta ${delta.startsWith('-') ? 'neg' : 'pos'}`}>{delta}</div>}
      </div>
    </div>
  );
};

export default StatCard;
