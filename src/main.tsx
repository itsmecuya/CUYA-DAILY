import React from 'react';
import ReactDOM from 'react-dom/client';
import { App } from './App';
import './index.css';
import { CuyaProvider } from './store/cuyaStore';

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <CuyaProvider>
      <App />
    </CuyaProvider>
  </React.StrictMode>,
);
