export function Spinner({ size = 16 }: { size?: number }) {
  return (
    <div
      className="inline-block animate-spin rounded-full border-2 border-gray-600 border-t-brand"
      style={{ width: size, height: size }}
    />
  );
}
