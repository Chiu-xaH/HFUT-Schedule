import { Nav } from './components/Nav'
import { useReveal } from './hooks/useReveal'
import { Hero } from './sections/Hero'
import { Features } from './sections/Features'
import { Design } from './sections/Design'
import { Screens } from './sections/Screens'
import { Download } from './sections/Download'
import { Faq } from './sections/Faq'
import { Footer } from './sections/Footer'
import './components/Button.css'

function App() {
  useReveal()

  return (
    <>
      <Nav />
      <main>
        <Hero />
        <Features />
        <Design />
        <Screens />
        <Download />
        <Faq />
      </main>
      <Footer />
    </>
  )
}

export default App
