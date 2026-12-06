# 聚在工大 · 官网落地页

为 [HFUT-Schedule](https://github.com/Chiu-xaH/HFUT-Schedule) 构建的介绍与下载页，React + TypeScript + Vite。

## 开发

```bash
cd web
npm install
npm run dev      # http://localhost:5173
npm run build    # 产物在 web/dist
npm run preview
```

## 部署

推送到 `dev` 分支且改动涉及 `web/` 时，`.github/workflows/web.yml` 会自动构建并发布到 GitHub Pages。
首次使用需在仓库 Settings → Pages 中将 Source 设为 **GitHub Actions**。

构建使用相对路径（`base: './'`），因此仓库 Pages 子路径（`/<repo>/`）与自定义域名均可直接工作。

## 目录

- `src/data.ts` — 站点文案、版本信息、下载渠道等数据，改内容改这里
- `src/sections/` — 首屏、功能、设计、截图、下载、FAQ、页脚
- `src/components/` — 导航、图标、按钮样式
- `public/img/` — 由仓库根目录 `src/img` 压缩而来的截图与封面
