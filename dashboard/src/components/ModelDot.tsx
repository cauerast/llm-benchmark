import { modelColor } from '../colors';

export default function ModelDot({ model }: { model: string }) {
  return <span className="model-dot" style={{ background: modelColor(model) }} aria-hidden="true" />;
}
