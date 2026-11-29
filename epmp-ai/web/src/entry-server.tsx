import { renderToPipeableStream } from 'react-dom/server';
import { App } from './App';
import type { PageData } from './planning';

export function renderPage(initial: PageData, assets: { script: string; styles: string[] },
  options: Parameters<typeof renderToPipeableStream>[1]) {
  const serialized = JSON.stringify(initial).replace(/</g, '\\u003c');
  return renderToPipeableStream(
    <html lang="en">
      <head>
        <meta charSet="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <title>Project plan builder | EPMP</title>
        {assets.styles.map((file) => <link key={file} rel="stylesheet" href={file} />)}
      </head>
      <body>
        <div id="app"><App initial={initial} /></div>
        <script id="planning-data" type="application/json">{serialized}</script>
      </body>
    </html>,
    { ...options, bootstrapModules: [assets.script] },
  );
}
