import { useEffect, useState } from 'react'
import { APP, NAV } from '../data'
import { Icon } from './Icon'
import './Nav.css'

export function Nav() {
  const [scrolled, setScrolled] = useState(false)
  const [dark, setDark] = useState(false)
  const [open, setOpen] = useState(false)

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 12)
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  // 顶栏压在深色区块上时反转为浅色文字
  useEffect(() => {
    const zones = Array.from(document.querySelectorAll<HTMLElement>('.on-dark'))
    if (!zones.length) return
    const onScroll = () => {
      const y = 8
      const hit = zones.some((z) => {
        const r = z.getBoundingClientRect()
        return r.top <= y && r.bottom > y
      })
      setDark(hit)
    }
    onScroll()
    window.addEventListener('scroll', onScroll, { passive: true })
    window.addEventListener('resize', onScroll)
    return () => {
      window.removeEventListener('scroll', onScroll)
      window.removeEventListener('resize', onScroll)
    }
  }, [])

  useEffect(() => {
    document.body.style.overflow = open ? 'hidden' : ''
    return () => {
      document.body.style.overflow = ''
    }
  }, [open])

  return (
    <header
      className={`nav ${scrolled ? 'is-scrolled' : ''} ${open ? 'is-open' : ''} ${
        dark && !open ? 'is-dark' : ''
      }`}
    >
      <div className="nav-inner container">
        <a className="nav-brand" href="#top" onClick={() => setOpen(false)}>
          <img src="./img/logo.png" alt="" width={36} height={36} />
          <span className="nav-brand-text">
            <strong>{APP.name}</strong>
            <small>{APP.nameEn}</small>
          </span>
        </a>

        <nav className="nav-links" aria-label="主导航">
          {NAV.map((item) => (
            <a key={item.href} href={item.href}>
              {item.label}
            </a>
          ))}
        </nav>

        <div className="nav-actions">
          <a className="nav-ghost" href={APP.repo} target="_blank" rel="noreferrer">
            <Icon name="github" size={17} />
            GitHub
          </a>
          <a className="btn btn-primary btn-sm nav-cta" href={APP.download} target="_blank" rel="noreferrer">
            下载
            <Icon name="download" size={16} />
          </a>
          <button
            className="nav-burger"
            aria-label={open ? '关闭菜单' : '打开菜单'}
            aria-expanded={open}
            onClick={() => setOpen((v) => !v)}
          >
            <span />
            <span />
          </button>
        </div>
      </div>

      <div className="nav-sheet" onClick={() => setOpen(false)}>
        <div className="nav-sheet-inner">
          {NAV.map((item, i) => (
            <a key={item.href} href={item.href} style={{ animationDelay: `${i * 40}ms` }}>
              {item.label}
            </a>
          ))}
          <a href={APP.download} target="_blank" rel="noreferrer" className="btn btn-primary">
            下载 APK
          </a>
        </div>
      </div>
    </header>
  )
}
