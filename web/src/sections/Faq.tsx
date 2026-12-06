import { useState } from 'react'
import { FAQ } from '../data'
import { Icon } from '../components/Icon'
import './Faq.css'

export function Faq() {
  const [open, setOpen] = useState<number | null>(0)

  return (
    <section className="section faq" id="faq">
      <div className="container faq-inner">
        <div className="section-head reveal faq-head">
          <span className="eyebrow">
            <span className="dot" />
            FAQ
          </span>
          <h2>
            你可能想知道
            <br />
            的<span className="highlight">几件事</span>
          </h2>
          <p>还有别的疑问？可以发邮件到 zsh0908@outlook.com，或在 GitHub 提 Issue。</p>
        </div>

        <div className="faq-list reveal">
          {FAQ.map((item, i) => {
            const isOpen = open === i
            return (
              <div key={item.q} className={`faq-item ${isOpen ? 'is-open' : ''}`}>
                <h3>
                  <button
                    aria-expanded={isOpen}
                    aria-controls={`faq-panel-${i}`}
                    onClick={() => setOpen(isOpen ? null : i)}
                  >
                    <span>{item.q}</span>
                    <span className="faq-toggle">
                      <Icon name="chevron" size={18} strokeWidth={2.4} />
                    </span>
                  </button>
                </h3>
                <div className="faq-panel" id={`faq-panel-${i}`} role="region">
                  <p>{item.a}</p>
                </div>
              </div>
            )
          })}
        </div>
      </div>
    </section>
  )
}
