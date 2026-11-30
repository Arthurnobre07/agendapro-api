interface Props {
  loading?: boolean;
  error?: string;
  empty?: boolean;
  emptyMessage?: string;
  loadingMessage?: string;
  onRetry?: () => void;
  children?: React.ReactNode;
}

export function StateBlock({
  loading,
  error,
  empty,
  emptyMessage = 'Nada encontrado por aqui.',
  loadingMessage = 'Carregando...',
  onRetry,
  children,
}: Props) {
  if (loading) return <p className="state">{loadingMessage}</p>;

  if (error) {
    return (
      <div className="error" role="alert">
        {error}
        {onRetry && (
          <button type="button" onClick={onRetry}>
            Tentar novamente
          </button>
        )}
      </div>
    );
  }

  if (empty) return <p className="state">{emptyMessage}</p>;

  return <>{children}</>;
}
