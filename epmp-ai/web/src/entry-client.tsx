import { hydrateRoot } from 'react-dom/client';
import { App } from './App';
import type { PageData } from './planning';
import './styles.css';

const initial = JSON.parse(document.getElementById('planning-data')!.textContent!) as PageData;
hydrateRoot(document.getElementById('app')!, <App initial={initial} />);
