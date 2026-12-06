import { APP } from '../data'
import { Icon } from '../components/Icon'
import './Download.css'

const CHANNELS = [
  {
    name: 'GitHub Releases',
    desc: '正式版，提供 arm64 / x86_64 / 通用包',
    href: APP.download,
    primary: true,
    tag: '推荐',
  },
  {
    name: 'F-Droid',
    desc: '经过重签名，与其他渠道无法覆盖安装',
    href: APP.fdroid,
  },
  {
    name: 'Gitee',
    desc: '仅 arm64，且支持增量更新',
    href: 'https://gitee.com/chiu-xah/HFUT-Schedule/releases/tag/Android',
  },
  {
    name: '开发版 Dev',
    desc: '随 dev 分支 CI 构建，尝鲜用',
    href: APP.devRelease,
  },
]

export function Download() {
  return (
    <section className="section download" id="download">
      <div className="container">
        <div className="download-card reveal">
          <div className="download-orbs" aria-hidden="true">
            <span />
            <span />
            <span />
          </div>

          <div className="download-main">
            <span className="eyebrow download-eyebrow">
              <span className="dot" />
              Download
            </span>
            <h2>
              现在就装到手机上
              <br />
              <span className="download-muted">明天上课就派上用场</span>
            </h2>
            <p>
              最新正式版 <strong>{APP.version}</strong>，发布于 {APP.date}。需要 {APP.minAndroid} 及以上。
            </p>

            <div className="download-actions">
              <a className="btn btn-sun btn-lg" href={APP.download} target="_blank" rel="noreferrer">
                <Icon name="download" size={19} />
                下载 APK
                <span className="download-size">{APP.apkSize}</span>
              </a>
              <a className="btn btn-secondary btn-lg" href={APP.repo} target="_blank" rel="noreferrer">
                <Icon name="github" size={18} />
                源代码
              </a>
            </div>

            <ul className="download-facts">
              <li>
                <Icon name="shield" size={16} />
                开源、免费、无广告
              </li>
              <li>
                <Icon name="wifi" size={16} />
                登录后断网可用
              </li>
              <li>
                <Icon name="bolt" size={16} />
                平均每周更新
              </li>
            </ul>
          </div>

          <div className="download-side">
            <figure className="store-card">
              <img src="./img/logo.png" alt={APP.name} />
              <figcaption>
                <strong>{APP.name}</strong>
                <span>{APP.nameEn} · {APP.version}</span>
                <em>教育</em>
              </figcaption>
            </figure>

            <div className="channel-list">
              {CHANNELS.map((c) => (
                <a
                  key={c.name}
                  className={`channel ${c.primary ? 'is-primary' : ''}`}
                  href={c.href}
                  target="_blank"
                  rel="noreferrer"
                >
                  <span className="channel-info">
                    <strong>
                      {c.name}
                      {c.tag && <i className="channel-tag">{c.tag}</i>}
                    </strong>
                    <span>{c.desc}</span>
                  </span>
                  <Icon name="arrow" size={18} />
                </a>
              ))}
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}
