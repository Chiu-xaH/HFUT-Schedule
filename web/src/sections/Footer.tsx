import { APP } from '../data'
import { Icon } from '../components/Icon'
import './Footer.css'

const LINKS = [
  { label: '更新日志', href: `${APP.repo}/tree/dev/docs/update` },
  { label: '开发文档', href: `${APP.repo}/blob/dev/docs/Developer.md` },
  { label: '架构介绍', href: `${APP.repo}/blob/dev/docs/Arch.md` },
  { label: 'Pull Request 规范', href: `${APP.repo}/blob/dev/docs/Rule.md` },
  { label: 'DeepLink', href: `${APP.repo}/blob/dev/docs/DeepLink.md` },
  { label: '校内 API', href: `${APP.repo}/blob/dev/docs/HfutApi.md` },
]

export function Footer() {
  return (
    <footer className="footer on-dark">
      <div className="container footer-top">
        <div className="footer-brand">
          <div className="footer-logo">
            <img src="./img/logo.png" alt="" width={40} height={40} />
            <div>
              <strong>{APP.name}</strong>
              <span>{APP.nameEn}</span>
            </div>
          </div>
          <p>{APP.tagline}。开源、免费、无广告，数据留在你的手机上。</p>
          <div className="footer-actions">
            <a className="btn btn-primary btn-invert" href={APP.download} target="_blank" rel="noreferrer">
              <Icon name="download" size={17} />
              下载 {APP.version}
            </a>
            <a className="btn btn-outline-light" href={APP.repo} target="_blank" rel="noreferrer">
              <Icon name="github" size={17} />
              GitHub
            </a>
          </div>
        </div>

        <div className="footer-col">
          <h4>资源</h4>
          <ul>
            {LINKS.slice(0, 3).map((l) => (
              <li key={l.label}>
                <a href={l.href} target="_blank" rel="noreferrer">
                  {l.label}
                </a>
              </li>
            ))}
          </ul>
        </div>

        <div className="footer-col">
          <h4>参与</h4>
          <ul>
            {LINKS.slice(3).map((l) => (
              <li key={l.label}>
                <a href={l.href} target="_blank" rel="noreferrer">
                  {l.label}
                </a>
              </li>
            ))}
            <li>
              <a href="mailto:zsh0908@outlook.com">邮件联系</a>
            </li>
          </ul>
        </div>

        <div className="footer-col">
          <h4>渠道</h4>
          <ul>
            <li>
              <a href={APP.download} target="_blank" rel="noreferrer">
                GitHub Releases
              </a>
            </li>
            <li>
              <a href={APP.fdroid} target="_blank" rel="noreferrer">
                F-Droid
              </a>
            </li>
            <li>
              <a href="https://gitee.com/chiu-xah/HFUT-Schedule" target="_blank" rel="noreferrer">
                Gitee
              </a>
            </li>
            <li>
              <a href={APP.devRelease} target="_blank" rel="noreferrer">
                Dev 开发版
              </a>
            </li>
          </ul>
        </div>
      </div>

      <div className="container footer-bottom">
        <span>© {new Date().getFullYear()} HFUT Schedule · 与合肥工业大学官方无关</span>
        <span>Built with React · Material Design 3 灵感</span>
      </div>
    </footer>
  )
}
