import React from 'react';

// Simple sparkline SVG chart (no external libs)
const Sparkline = ({ data = [], width = 200, height = 60, stroke = '#2563EB' }) => {
  if (!data || data.length === 0) return <svg width={width} height={height}></svg>;
  const min = Math.min(...data);
  const max = Math.max(...data);
  const range = max - min || 1;
  const step = width / (data.length - 1);
  const points = data.map((d, i) => `${i * step},${height - ((d - min) / range) * height}`).join(' ');

  return (
    <svg width={width} height={height} className="cc-sparkline">
      <polyline fill="none" stroke={stroke} strokeWidth="2" points={points} />
    </svg>
  );
};

export default Sparkline;
