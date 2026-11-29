import { useState, type FormEvent, type ReactNode } from 'react';
import {
  ArrowRight, CalendarDays, ClipboardList, GitBranch, Layers3, ListTree, LoaderCircle,
  ShieldAlert, Sparkles,
} from 'lucide-react';
import { streamDraft, type Brief, type PageData, type Risk, type WorkPackage } from './planning';

const emptyBrief = { projectName: '', description: '', startDate: '', endDate: '' };
const dateFormatter = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium',
  timeZone: 'UTC',
});

function displayDate(value: string) {
  return dateFormatter.format(new Date(value + 'T00:00:00Z'));
}

function saveDraftUrl(wbsId: string, risksId?: string) {
  const url = new URL(window.location.href);
  url.searchParams.set('wbs', wbsId);
  if (risksId) url.searchParams.set('risks', risksId);
  else url.searchParams.delete('risks');
  window.history.replaceState(null, '', url);
}

export function App({ initial }: { initial: PageData }) {
  const [brief, setBrief] = useState<Brief>(initial.wbs?.project ?? emptyBrief);
  const [displayBrief, setDisplayBrief] = useState<Brief | null>(initial.wbs?.project ?? null);
  const [workPackages, setWorkPackages] = useState(initial.wbs?.rows ?? []);
  const [risks, setRisks] = useState(initial.risks?.rows ?? []);
  const [wbsId, setWbsId] = useState(initial.wbs?.id);
  const [risksId, setRisksId] = useState(initial.risks?.id);
  const [working, setWorking] = useState<'wbs' | 'risks' | null>(null);
  const [error, setError] = useState(initial.error);

  function update(field: keyof Brief, value: string) {
    setBrief((current) => ({ ...current, [field]: value }));
  }

  async function generateRisks(savedWbsId: string) {
    setWorking('risks');
    setError('');
    setRisks([]);
    try {
      const id = await streamDraft<Risk>('risks', { wbsId: savedWbsId }, (row) => {
        setRisks((current) => [...current, row]);
      });
      setRisksId(id);
      saveDraftUrl(savedWbsId, id);
    } catch (failure) {
      setRisks([]);
      setError(failure instanceof Error ? failure.message : 'Risk generation failed.');
    } finally {
      setWorking(null);
    }
  }

  async function generatePlan(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (working) return;
    const submitted = {
      ...brief,
      projectName: brief.projectName.trim(),
      description: brief.description.trim(),
    };
    if (!submitted.projectName || !submitted.description) {
      setError('Enter a project name and description.');
      return;
    }
    if (submitted.endDate < submitted.startDate) {
      setError('The end date must be on or after the start date.');
      return;
    }

    setDisplayBrief(submitted);
    setWorkPackages([]);
    setRisks([]);
    setError('');
    setWorking('wbs');
    try {
      const id = await streamDraft<WorkPackage>('wbs', submitted, (row) => {
        setWorkPackages((current) => [...current, row]);
      });
      setWbsId(id);
      setRisksId(undefined);
      saveDraftUrl(id);
      await generateRisks(id);
    } catch (failure) {
      setWorkPackages(workPackages);
      setRisks(risks);
      setDisplayBrief(displayBrief);
      setError(failure instanceof Error ? failure.message : 'WBS generation failed.');
      setWorking(null);
    }
  }

  const status = working === 'wbs' ? 'Generating the work breakdown structure.'
    : working === 'risks' ? 'Generating the risk register from the saved WBS.'
      : risksId ? 'The work breakdown and risk register drafts are saved.'
        : wbsId ? 'The work breakdown draft is saved.' : '';

  return (
    <div className="workspace">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark"><Layers3 size={21} aria-hidden="true" /></span>
          <div><strong>EPMP</strong><span>Project workspace</span></div>
        </div>
        <nav className="navigation" aria-label="Workspace">
          <a href="#project-details"><ClipboardList size={17} aria-hidden="true" />Project details</a>
          <a href="#work-breakdown"><ListTree size={17} aria-hidden="true" />Work breakdown</a>
          <a href="#risk-register"><ShieldAlert size={17} aria-hidden="true" />Risk register</a>
        </nav>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <span>Project planning</span><span className="separator" aria-hidden="true">/</span><strong>WBS &amp; risks</strong>
        </header>

        <main className="content">
          <div className="intro">
            <h1>Project plan builder</h1>
            <p>Describe your project and set its dates to draft a work breakdown structure and risk register.</p>
          </div>

          <section className="card intake" id="project-details" aria-labelledby="project-heading">
            <header className="card-heading">
              <span className="section-icon"><ClipboardList size={19} aria-hidden="true" /></span>
              <h2 id="project-heading">Project details</h2>
            </header>
            <form onSubmit={generatePlan}>
              <fieldset disabled={working !== null}>
                <div className="field">
                  <label htmlFor="project-name">Project name</label>
                  <input id="project-name" value={brief.projectName} maxLength={120}
                    placeholder="e.g. Supplier onboarding portal" required
                    onChange={(event) => update('projectName', event.target.value)} />
                </div>
                <div className="field description">
                  <label htmlFor="description">What is the project about?</label>
                  <textarea id="description" value={brief.description} rows={3} maxLength={4000}
                    placeholder="Describe the objective, key deliverables, and any known constraints."
                    required onChange={(event) => update('description', event.target.value)} />
                </div>
                <div className="dates">
                  <div className="field">
                    <label htmlFor="start-date">Start date</label>
                    <input id="start-date" type="date" value={brief.startDate} min="0001-01-01" max="9999-12-31"
                      required onChange={(event) => update('startDate', event.target.value)} />
                  </div>
                  <div className="field">
                    <label htmlFor="end-date">End date</label>
                    <input id="end-date" type="date" value={brief.endDate}
                      min={brief.startDate || '0001-01-01'} max="9999-12-31" required
                      onChange={(event) => update('endDate', event.target.value)} />
                  </div>
                </div>
                <div className="form-footer">
                  <button className="primary-button" type="submit">
                    {working ? <LoaderCircle className="spinner" size={17} aria-hidden="true" />
                      : <Sparkles size={17} aria-hidden="true" />}
                    {working ? 'Generating draft…' : 'Generate project plan'}
                    {!working && <ArrowRight size={16} aria-hidden="true" />}
                  </button>
                  <span>Review AI-generated drafts before using them.</span>
                </div>
              </fieldset>
            </form>
          </section>

          <p className="sr-only" role="status">{status}</p>
          {error && <div className="error" role="alert"><ShieldAlert size={18} aria-hidden="true" />{error}</div>}

          <div className="results-heading">
            <div>
              <h2>{displayBrief?.projectName ?? 'Planning outputs'}</h2>
              {displayBrief && <p className="schedule">
                <CalendarDays size={15} aria-hidden="true" />
                {displayDate(displayBrief.startDate)} – {displayDate(displayBrief.endDate)}
              </p>}
            </div>
            {wbsId && !risksId && !working && <button type="button" className="secondary-button"
              onClick={() => void generateRisks(wbsId)}>Generate risks</button>}
          </div>

          <div className="results">
            <ResultCard id="work-breakdown" title="Work breakdown structure"
              icon={<GitBranch size={19} aria-hidden="true" />} count={workPackages.length}
              unit={workPackages.length === 1 ? 'item' : 'items'} working={working === 'wbs'}
              empty={working === 'wbs' ? 'Building the work breakdown…'
                : 'Work packages, deliverables, and dates will appear here.'}>
              <table className="wbs-table">
                <caption className="sr-only">Work breakdown structure draft</caption>
                <thead><tr>
                  <th scope="col">WBS</th><th scope="col">Work package / deliverable</th><th scope="col">Dates</th>
                </tr></thead>
                <tbody>{workPackages.map((row) => {
                  const isChild = row.code.includes('.');
                  return (
                    <tr key={row.code} className={isChild ? 'work-package' : 'phase'}>
                      <th scope="row"><code>{row.code}</code></th>
                      <td><strong>{row.title}</strong><span className="secondary-text">{row.deliverable}</span></td>
                      <td className="row-dates">
                        <time dateTime={row.startDate}>{displayDate(row.startDate)}</time>
                        <span>to <time dateTime={row.endDate}>{displayDate(row.endDate)}</time></span>
                      </td>
                    </tr>
                  );
                })}</tbody>
              </table>
            </ResultCard>
            <ResultCard id="risk-register" title="Risk register"
              icon={<ShieldAlert size={19} aria-hidden="true" />} count={risks.length}
              unit={risks.length === 1 ? 'risk' : 'risks'} working={working === 'risks'}
              empty={working === 'risks' ? 'Assessing project risks…'
                : working === 'wbs' ? 'Risk generation starts after the WBS is saved.'
                  : 'Potential risks, ratings, and mitigations will appear here.'}>
              <table className="risk-table">
                <caption className="sr-only">Project risk register draft</caption>
                <thead><tr>
                  <th scope="col">Risk</th><th scope="col">Likelihood<br />Impact</th><th scope="col">Mitigation</th>
                </tr></thead>
                <tbody>{risks.map((risk) => (
                  <tr key={risk.code}>
                    <th scope="row">
                      <span className="risk-reference"><code>{risk.code}</code>{risk.wbsCode && <span>WBS {risk.wbsCode}</span>}</span>
                      {risk.description}
                    </th>
                    <td>
                      <span className={'rating ' + risk.likelihood.toLowerCase()}>{risk.likelihood}<span className="sr-only"> likelihood</span></span>
                      <span className={'rating ' + risk.impact.toLowerCase()}>{risk.impact}<span className="sr-only"> impact</span></span>
                    </td>
                    <td>{risk.mitigation}</td>
                  </tr>
                ))}</tbody>
              </table>
            </ResultCard>
          </div>
        </main>
      </div>
    </div>
  );
}

function ResultCard({ id, title, icon, count, unit, working, empty, children }: {
  id: string;
  title: string;
  icon: ReactNode;
  count: number;
  unit: string;
  working: boolean;
  empty: string;
  children: ReactNode;
}) {
  return (
    <section className="card result" id={id} aria-labelledby={id + '-title'} aria-busy={working}>
      <header className="card-heading">
        <span className="section-icon">{icon}</span>
        <h3 id={id + '-title'}>{title}</h3>
        <span className="count">{count} {unit}</span>
      </header>
      {count > 0
        ? <div className="table-wrap" tabIndex={0} role="region" aria-label={title + ' table'}>{children}</div>
        : <div className="empty-state"><span aria-hidden="true">
          {working ? <LoaderCircle className="spinner" size={22} /> : icon}</span><p>{empty}</p></div>}
    </section>
  );
}
