type IconProps = {
  name: string
  size?: number
  className?: string
  strokeWidth?: number
}

const PATHS: Record<string, React.ReactNode> = {
  calendar: (
    <>
      <rect x="3" y="4.5" width="18" height="16" rx="4" />
      <path d="M3 9.5h18M8 3v3M16 3v3" />
      <path d="M7.5 13.5h3v3h-3z" fill="currentColor" stroke="none" />
    </>
  ),
  compass: (
    <>
      <circle cx="12" cy="12" r="9" />
      <path d="M15.4 8.6l-2 4.8-4.8 2 2-4.8z" />
    </>
  ),
  trophy: (
    <>
      <path d="M8 4h8v4a4 4 0 0 1-8 0z" />
      <path d="M8 5H5.5a2.5 2.5 0 0 0 2.6 3.5M16 5h2.5a2.5 2.5 0 0 1-2.6 3.5" />
      <path d="M12 12v4M9 20h6M10 20v-2.5h4V20" />
    </>
  ),
  'cloud-off': (
    <>
      <path d="M7 18h9a4 4 0 0 0 1.6-7.7A6 6 0 0 0 7.2 8.2" />
      <path d="M5.3 9.6A4.5 4.5 0 0 0 7 18" />
      <path d="M4 4l16 16" />
    </>
  ),
  phone: (
    <>
      <rect x="6.5" y="2.5" width="11" height="19" rx="3.5" />
      <path d="M11 18.5h2" />
    </>
  ),
  sparkles: (
    <>
      <path d="M12 3l1.7 4.6L18.5 9l-4.8 1.4L12 15l-1.7-4.6L5.5 9l4.8-1.4z" />
      <path d="M18.5 15.5l.8 2 2 .8-2 .8-.8 2-.8-2-2-.8 2-.8z" />
    </>
  ),
  arrow: <path d="M5 12h13M13 6l6 6-6 6" />,
  check: <path d="M4.5 12.5l5 5 10-11" />,
  download: <path d="M12 4v11M7.5 10.5L12 15l4.5-4.5M5 19h14" />,
  github: (
    <path
      d="M12 2.5a9.5 9.5 0 0 0-3 18.5c.5.1.7-.2.7-.5v-1.7c-2.7.6-3.2-1.3-3.2-1.3-.4-1.1-1-1.4-1-1.4-.9-.6.1-.6.1-.6 1 .1 1.5 1 1.5 1 .9 1.5 2.3 1.1 2.9.8.1-.6.3-1.1.6-1.3-2.1-.2-4.4-1.1-4.4-4.8 0-1.1.4-1.9 1-2.6-.1-.2-.4-1.2.1-2.5 0 0 .8-.3 2.7 1a9.3 9.3 0 0 1 4.9 0c1.9-1.3 2.7-1 2.7-1 .5 1.3.2 2.3.1 2.5.6.7 1 1.5 1 2.6 0 3.7-2.3 4.6-4.4 4.8.3.3.6.9.6 1.8v2.7c0 .3.2.6.7.5A9.5 9.5 0 0 0 12 2.5z"
      fill="currentColor"
      stroke="none"
    />
  ),
  chevron: <path d="M6 9l6 6 6-6" />,
  bolt: <path d="M13 2.5L4.5 13.5H11l-1 8 8.5-11H12z" />,
  shield: (
    <>
      <path d="M12 3l7 3v5.5c0 4.3-3 7.6-7 9.5-4-1.9-7-5.2-7-9.5V6z" />
      <path d="M9 12l2 2 4-4" />
    </>
  ),
  wifi: (
    <>
      <path d="M3.5 9.5a12 12 0 0 1 17 0M6.5 13a7.5 7.5 0 0 1 11 0M9.5 16.3a3 3 0 0 1 5 0" />
      <circle cx="12" cy="19.5" r=".9" fill="currentColor" stroke="none" />
    </>
  ),
}

export function Icon({ name, size = 20, className, strokeWidth = 1.9 }: IconProps) {
  return (
    <svg
      className={className}
      width={size}
      height={size}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth={strokeWidth}
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      {PATHS[name]}
    </svg>
  )
}
