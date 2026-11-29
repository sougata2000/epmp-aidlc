export type Brief = {
  projectName: string;
  description: string;
  startDate: string;
  endDate: string;
};

export type WorkPackage = {
  code: string;
  title: string;
  deliverable: string;
  startDate: string;
  endDate: string;
};

type Rating = 'LOW' | 'MEDIUM' | 'HIGH';

export type Risk = {
  code: string;
  description: string;
  likelihood: Rating;
  impact: Rating;
  mitigation: string;
  wbsCode: string | null;
};

export type Wbs = { id: string; project: Brief; rows: WorkPackage[] };
export type RiskRegister = { id: string; project: Brief; wbsId: string | null; rows: Risk[] };
export type PageData = { wbs: Wbs | null; risks: RiskRegister | null; error: string };

export async function streamDraft<Row>(
  kind: 'wbs' | 'risks',
  request: Brief | { wbsId: string },
  onRow: (row: Row) => void,
): Promise<string> {
  const response = await fetch('/api/v1/ai/' + kind, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Accept: 'text/event-stream, application/problem+json',
    },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    const problem = await response.json().catch(() => null);
    throw new Error(problem?.detail || 'The planning service is unavailable. Please try again.');
  }
  if (!response.body || !response.headers.get('content-type')?.startsWith('text/event-stream')) {
    throw new Error('The planning service returned an unexpected response.');
  }

  const reader = response.body.pipeThrough(new TextDecoderStream()).getReader();
  let buffer = '';
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      buffer += value;
      let boundary = /\r?\n\r?\n/.exec(buffer);
      while (boundary) {
        const frame = buffer.slice(0, boundary.index);
        buffer = buffer.slice(boundary.index + boundary[0].length);
        const lines = frame.split(/\r?\n/);
        const event = lines.find((line) => line.startsWith('event:'))?.slice(6).trim();
        const data = lines.filter((line) => line.startsWith('data:'))
          .map((line) => line.slice(5).replace(/^ /, '')).join('\n');
        if (event === 'row') onRow(JSON.parse(data) as Row);
        if (event === 'complete') return JSON.parse(data).id;
        if (event === 'error') throw new Error(JSON.parse(data).message);
        boundary = /\r?\n\r?\n/.exec(buffer);
      }
    }
    throw new Error('The connection closed before the draft was saved. Please try again.');
  } finally {
    await reader.cancel().catch(() => undefined);
    reader.releaseLock();
  }
}
