import ModelDot from './ModelDot';

export default function ModelName({ model }: { model: string }) {
  return (
    <span className="model-name">
      <ModelDot model={model} />
      {model}
    </span>
  );
}
