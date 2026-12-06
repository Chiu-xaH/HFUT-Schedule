import { APP, STATS } from '../data'
import { Icon } from '../components/Icon'
import './Hero.css'

const PILLS = ['Material 3', '断网可用', '无需服务器', '40+ 场景']

export function Hero() {
  return (
    <section className="hero" id="top">
      <div className="hero-orbs" aria-hidden="true">
        <span className="orb orb-a" />
        <span className="orb orb-b" />
        <span className="orb orb-c" />
        <span className="hero-grid" />
      </div>

      <div className="container hero-inner">
        <div className="hero-copy">
          <span className="hero-badge">
            <span className="hero-badge-dot" />
            最新版本 {APP.version} · {APP.date}
          </span>

          <h1 className="hero-title">
            把整个校园
            <br />
            装进<span className="highlight">一个 App</span>
          </h1>

          <p className="hero-sub">
            <strong>{APP.name}</strong> 是面向合肥工业大学本科生的校园服务聚合应用。
            课表、成绩、余额、报修、校车、通知……你每天要点开的 40+ 个场景，现在都在同一个地方，
            没网也能用。
          </p>

          <div className="hero-actions">
            <a className="btn btn-primary btn-lg" href={APP.download} target="_blank" rel="noreferrer">
              <Icon name="download" size={19} />
              立即下载
              <span className="btn-meta">{APP.apkSize}</span>
            </a>
            <a className="btn btn-secondary btn-lg" href={APP.repo} target="_blank" rel="noreferrer">
              <Icon name="github" size={18} />
              在 GitHub 上查看
            </a>
          </div>

          <ul className="hero-pills">
            {PILLS.map((p) => (
              <li key={p}>
                <Icon name="check" size={14} strokeWidth={2.6} />
                {p}
              </li>
            ))}
          </ul>
        </div>

        <div className="hero-stage" aria-label="应用界面预览">
          <div className="hero-glow" aria-hidden="true" />

          <figure className="float-card float-schedule reveal in">
            <img src="./img/shot-schedule.jpg" alt="聚在工大的课程表界面" fetchPriority="high" />
            <figcaption>
              <span className="fc-label">课程表</span>
              <span className="fc-sub">第 3 周 · 周五</span>
            </figcaption>
          </figure>

          <figure className="float-card float-query reveal in" style={{ '--d': '120ms' } as React.CSSProperties}>
            <img src="./img/shot-query.png" alt="聚在工大的查询中心界面" loading="lazy" />
            <figcaption>
              <span className="fc-label">查询中心</span>
              <span className="fc-sub">图书馆 · 校车 · 热水</span>
            </figcaption>
          </figure>

          <div className="float-chip chip-balance">
            <span className="chip-icon">
              <Icon name="bolt" size={16} />
            </span>
            <div>
              <small>一卡通余额</small>
              <strong>¥ 128.40</strong>
            </div>
          </div>

          <div className="float-chip chip-class">
            <span className="chip-dot" />
            <div>
              <small>下一节 · 10:10</small>
              <strong>网络与信息安全技术</strong>
              <em>新安 316</em>
            </div>
          </div>

          <div className="float-chip chip-offline">
            <span className="chip-icon chip-icon-green">
              <Icon name="wifi" size={15} />
            </span>
            离线可用
          </div>
        </div>
      </div>

      <div className="container">
        <dl className="stats reveal">
          {STATS.map((s, i) => (
            <div key={s.label} className={`stat stat-${s.tone}`} style={{ '--d': `${i * 70}ms` } as React.CSSProperties}>
              <dt>{s.value}</dt>
              <dd>{s.label}</dd>
            </div>
          ))}
        </dl>
      </div>
    </section>
  )
}
