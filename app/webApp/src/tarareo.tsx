import React from 'react';
import ReactDOM from 'react-dom/client';
import { Tarareo } from './tarareo/Tarareo.tsx';

const rootElement = document.getElementById('root');
if (!rootElement) throw new Error('Failed to find the root element');

ReactDOM.createRoot(rootElement).render(
  <React.StrictMode>
    <Tarareo />
  </React.StrictMode>
);
