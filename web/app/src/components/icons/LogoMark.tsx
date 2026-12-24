import markSvg from '@/assets/logo-mark.svg?raw';

const markup = markSvg.replace(/width="\d+" height="\d+"/, 'width="100%" height="100%"');
const bareMarkup = markup.replace(/<rect[^>]*\/>/, '').replace('0 0 200 200', '20 20 160 160');

export function LogoMark({ size = 20, className, bare = false }: { size?: number; className?: string; bare?: boolean }) {
  return (
    <span
      aria-hidden="true"
      className={className}
      style={{ display: 'inline-flex', width: size, height: size }}
      dangerouslySetInnerHTML={{ __html: bare ? bareMarkup : markup }}
    />
  );
}
