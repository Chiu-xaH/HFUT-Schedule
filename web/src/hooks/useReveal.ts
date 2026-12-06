import { useEffect } from 'react'

/** 进入视口后给 .reveal 元素加上 .in，做一次性揭示 */
export function useReveal() {
  useEffect(() => {
    const nodes = Array.from(document.querySelectorAll<HTMLElement>('.reveal:not(.in)'))
    if (!('IntersectionObserver' in window)) {
      nodes.forEach((n) => n.classList.add('in'))
      return
    }
    const io = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            entry.target.classList.add('in')
            io.unobserve(entry.target)
          }
        }
      },
      { rootMargin: '0px 0px -10% 0px', threshold: 0.12 },
    )
    nodes.forEach((n) => io.observe(n))
    return () => io.disconnect()
  }, [])
}

/** 整页长截图专用：所有揭示元素立即显示 */
export function revealAll() {
  document.querySelectorAll<HTMLElement>('.reveal').forEach((n) => n.classList.add('in'))
}
