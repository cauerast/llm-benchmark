// One stable color per model, used by the lanes, the charts and the answer list.
const KNOWN: Record<string, string> = {
  'llama3.2:3b': '#2B50D6',
  'fake-fast': '#0F8A7E',
  'fake-slow': '#C77A0A',
  'fake-unstable': '#B03A7A',
};

const EXTRA = ['#6B4FBF', '#3C7A2E', '#B8452F', '#1F6F99'];

export function modelColor(model: string): string {
  if (KNOWN[model]) {
    return KNOWN[model];
  }
  let h = 0;
  for (const c of model) {
    h = (h * 31 + c.charCodeAt(0)) >>> 0;
  }
  return EXTRA[h % EXTRA.length];
}
