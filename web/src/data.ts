export const APP = {
  name: '聚在工大',
  nameEn: 'HFUT Schedule',
  tagline: '为合肥工业大学本科生打造的校园服务聚合 App',
  version: 'v4.22',
  date: '2026.12.03',
  apkSize: '27.4 MB',
  minAndroid: 'Android 8.0 / SDK 26+',
  repo: 'https://github.com/Chiu-xaH/HFUT-Schedule',
  download: 'https://github.com/Chiu-xaH/HFUT-Schedule/releases/latest',
  fdroid: 'https://f-droid.org/packages/com.hfut.schedule',
  devRelease: 'https://github.com/Chiu-xaH/HFUT-Schedule/releases/tag/Develop',
}

export const STATS = [
  { value: '40+', label: '场景与功能', tone: 'mint' },
  { value: '15k+', label: '日活用户', tone: 'sun' },
  { value: '250+', label: '版本迭代', tone: 'lilac' },
  { value: '10w+', label: '行代码沉淀', tone: 'peach' },
]

export type Feature = {
  icon: string
  title: string
  desc: string
  accent: string
  span?: 'wide' | 'tall'
  visual?: { image: string; alt: string }
}

export const FEATURES: Feature[] = [
  {
    icon: 'calendar',
    title: '课表，是首页的样子',
    desc: '周视图、时间线、自定义背景与深浅色，捏合手势即可切换布局。课程、教室、老师一目了然。',
    accent: 'sage',
  },
  {
    icon: 'compass',
    title: '查询中心',
    desc: '图书馆、校车、教室、热水、学信网……常用查询集中在一处，两列排布，点开即用。',
    accent: 'peach',
  },
  {
    icon: 'trophy',
    title: '成绩与 GPA',
    desc: '学分绩点、雷达图、培养方案完成情况，一次刷新全部就位。',
    accent: 'sun',
  },
  {
    icon: 'cloud-off',
    title: '断网也可用',
    desc: '核心逻辑内聚在端侧，登录后自动缓存，弱网、离线都不耽误上课。',
    accent: 'sky',
  },
  {
    icon: 'phone',
    title: '无需服务器',
    desc: '数据源汇聚在校端与端侧处理，不上传隐私，不依赖自建后端。',
    accent: 'lilac',
  },
  {
    icon: 'sparkles',
    title: '扫一扫、日历、校园卡',
    desc: '验证码识别、法定假日、校历、一卡通余额……细节都在你每天会点开的地方。',
    accent: 'rose',
  },
]

export const DESIGN_POINTS = [
  {
    title: 'Material 3 + 动态取色',
    desc: '以 Material Design 3 为基座，融合 shader 与实时模糊，取色随壁纸联动，风格始终统一。',
    image: 'img/dynamic-color.jpg',
    alt: '动态取色',
    accent: 'lilac',
  },
  {
    title: '分层模糊与液态玻璃',
    desc: 'Haze 层级模糊、液态玻璃组件、镜面着色器，在层级之间保留距离感。',
    image: 'img/liquid-glass.jpg',
    alt: '液态玻璃',
    accent: 'sky',
  },
  {
    title: '一镜到底的转场',
    desc: '自研第二代全局转场动画体系，页面、容器与浮窗共享同一套动势，符合直觉。',
    image: 'img/shader.jpg',
    alt: '启动台过渡',
    accent: 'sage',
  },
]

export const FAQ = [
  {
    q: '如何开始使用？',
    a: '在联网环境下安装并打开 App，填入学号与信息门户密码登录，等待首页加载完成（底栏由暗变正常）即可使用。',
  },
  {
    q: '为什么有时需要重新登录？',
    a: '部分校内平台不支持持久登录，App 会在登录时选择性刷新已过期的平台，已获取的数据会自动缓存。',
  },
  {
    q: '需要安装哪个安装包？',
    a: 'GitHub 发布包包含 arm64、x86_64 与通用包三种，一般手机选择 arm64 即可；Gitee 仅提供 arm64，且支持增量更新。',
  },
  {
    q: 'F-Droid 版本有什么不同？',
    a: 'F-Droid 版本经过重签名，无法与其他渠道版本覆盖安装，且更新节奏较慢，一般不推荐。',
  },
  {
    q: '想体验尚未发布的功能？',
    a: '可安装开发版（Dev），它随 dev 分支提交由 CI 自动构建，不代表最终正式版的质量。',
  },
]

export const NAV = [
  { label: '功能', href: '#features' },
  { label: '设计', href: '#design' },
  { label: '截图', href: '#screens' },
  { label: '下载', href: '#download' },
  { label: '常见问题', href: '#faq' },
]
