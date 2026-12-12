import { ApiError } from '../apiError';

export default function ErrorMessage({ error }: { error: unknown }) {
  if (!error) {
    return null;
  }
  const message = error instanceof Error ? error.message : 'Unexpected error';
  const fields = error instanceof ApiError ? error.fields : undefined;

  return (
    <div className="error" role="alert">
      <strong>{message}</strong>
      {fields && (
        <ul>
          {Object.entries(fields).map(([field, text]) => (
            <li key={field}>
              {field}: {text}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}