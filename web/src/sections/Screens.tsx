import { APP } from '../data'
import { Icon } from '../components/Icon'
import './Screens.css'

const SHOTS = [
  { src: './img/shot-schedule.jpg', label: '课程表', note: '周视图 / 捏合切换' },
  { src: './img/shot-query.png', label: '查询中心', note: '两列快捷入口' },
  { src: './img/shader.jpg', label: '启动台', note: 'shader 实时模糊' },
  { src: './img/back.jpg', label: '登录与通知', note: '教务登录 · 通知公告' },
]

export function Screens() {
  return (
    <section className="section screens" id="screens">
      <div className="container">
        <div className="section-head center reveal">
          <span className="eyebrow">
            <span className="dot" />
            Gallery
          </span>
          <h2>
            界面，<span className="highlight">自己会说话</span>
          </h2>
          <p>以下截图来自 {APP.version}，实际效果以最新版本为准。</p>
        </div>
      </div>

      <div className="screens-track" aria-label="界面截图">
        {SHOTS.map((s, i) => (
          <figure
            key={s.label}
            className="screen-card reveal"
            style={{ '--d': `${i * 80}ms` } as React.CSSProperties}
          >
            <div className={`screen-frame ${i < 2 ? 'is-phone' : 'is-wide'}`}>
              <img src={s.src} alt={`${s.label}界面`} loading="lazy" />
            </div>
            <figcaption>
              <strong>{s.label}</strong>
              <span>{s.note}</span>
            </figcaption>
          </figure>
        ))}
      </div>

      <div className="container">
        <a className="screens-more reveal" href={APP.repo} target="_blank" rel="noreferrer">
          在 GitHub 上查看更多
          <Icon name="arrow" size={18} />
        </a>
      </div>
    </section>
  )
}
