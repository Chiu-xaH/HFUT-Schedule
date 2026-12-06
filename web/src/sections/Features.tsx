import { FEATURES } from '../data'
import { Icon } from '../components/Icon'
import './Features.css'

export function Features() {
  return (
    <section className="section features" id="features">
      <div className="container">
        <div className="section-head reveal">
          <span className="eyebrow">
            <span className="dot" />
            Features
          </span>
          <h2>
            每天都要点开的，
            <br />
            现在<span className="highlight">只点一次</span>
          </h2>
          <p>
            教学、生活、校内服务三大类 40+ 场景，从课表到水电费，从通知到报修，聚在一个入口里。
          </p>
        </div>

        <div className="feature-grid">
          {FEATURES.map((f, i) => (
            <article
              key={f.title}
              className={`feature-card accent-${f.accent} reveal`}
              style={{ '--d': `${(i % 3) * 90}ms` } as React.CSSProperties}
            >
              <header>
                <span className="feature-icon">
                  <Icon name={f.icon} size={22} />
                </span>
                <h3>{f.title}</h3>
              </header>
              <p>{f.desc}</p>
            </article>
          ))}
        </div>
      </div>
    </section>
  )
}
