import { useEffect, useRef, useState } from 'react'
import { DESIGN_POINTS } from '../data'
import './Design.css'

export function Design() {
  const [active, setActive] = useState(0)
  const [hovered, setHovered] = useState<number | null>(null)
  const wrapRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    hoveredRef.current = hovered
  }, [hovered])

  // 滚动驱动：整段高度内依次切换三张设计卡片；鼠标悬停时暂停自动推进。
  // 只在“应切换的索引”发生变化时更新，避免高频 setState 打断过渡动画。
  const hoveredRef = useRef<number | null>(null)
  const stepCount = DESIGN_POINTS.length
  useEffect(() => {
    let frame = 0
    const onScroll = () => {
      cancelAnimationFrame(frame)
      frame = requestAnimationFrame(() => {
        const el = wrapRef.current
        if (!el) return
        const rect = el.getBoundingClientRect()
        const total = rect.height - window.innerHeight
        const p = Math.min(1, Math.max(0, -rect.top / Math.max(total, 1)))
        if (hoveredRef.current !== null) return
        const next = Math.min(stepCount - 1, Math.floor(p * stepCount * 0.999))
        setActive((prev) => (prev === next ? prev : next))
      })
    }
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    window.addEventListener('resize', onScroll)
    return () => {
      cancelAnimationFrame(frame)
      window.removeEventListener('scroll', onScroll)
      window.removeEventListener('resize', onScroll)
    }
  }, [stepCount])

  return (
    <section className="design on-dark" id="design" ref={wrapRef}>
      <div className="design-pin">
        <div className="container design-inner">
          <div className="design-copy">
            <span className="eyebrow">
              <span className="dot" />
              Design
            </span>
            <h2>
              好看，
              <br />
              而且要<span className="highlight">顺手</span>
            </h2>
            <p>
              以 Material Design 3 为基座，融合 shader、实时模糊与自研转场，风格简约统一，
              动效符合直觉。
            </p>

            <div className="design-steps" role="tablist" aria-label="设计特性">
              {DESIGN_POINTS.map((d, i) => (
                <button
                  key={d.title}
                  role="tab"
                  aria-selected={i === active}
                  className={`design-step ${i === active ? 'is-active' : ''} ${i < active ? 'is-done' : ''}`}
                  onClick={() => {
                    setHovered(i)
                    setActive(i)
                  }}
                  onMouseEnter={() => setHovered(i)}
                >
                  <span className="step-index">0{i + 1}</span>
                  <span className="step-body">
                    <strong>{d.title}</strong>
                    <span className="step-desc">{d.desc}</span>
                  </span>
                  <span className="step-bar" aria-hidden="true">
                    <i
                      style={{
                        transform: `scaleX(${i < active ? 1 : i > active ? 0 : 0.65})`,
                      }}
                    />
                  </span>
                </button>
              ))}
            </div>
          </div>

          <div
            className="design-stage"
            onMouseEnter={() => setHovered(active)}
            onMouseLeave={() => setHovered(null)}
          >
            <div className="design-glow" aria-hidden="true" />
            {DESIGN_POINTS.map((d, i) => (
              <figure
                key={d.title}
                className={`design-shot accent-${d.accent} ${i === active ? 'is-active' : ''} ${
                  i < active ? 'is-past' : ''
                }`}
              >
                <img src={d.image} alt={d.alt} loading="lazy" />
                <figcaption>{d.title}</figcaption>
              </figure>
            ))}
            <div className="design-dots" aria-hidden="true">
              {DESIGN_POINTS.map((d, i) => (
                <span key={d.title} className={i === active ? 'on' : ''} />
              ))}
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
