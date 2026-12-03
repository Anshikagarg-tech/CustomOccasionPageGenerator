import { useState } from 'react';
import { ArrowUpRight, Heart, Sparkles, Gift, Flower2, Cake, Star, Music2, ImagePlus, ChevronRight, X, WandSparkles } from 'lucide-react';

const occasions = [
  { name: 'Birthday', note: 'Make their day glow', icon: Cake, color: 'peach', emoji: '🎂' },
  { name: 'Anniversary', note: 'Celebrate your story', icon: Heart, color: 'rose', emoji: '💌' },
  { name: 'Just because', note: 'A little unexpected love', icon: Flower2, color: 'lavender', emoji: '🌷' },
  { name: 'Thank you', note: 'Say it from the heart', icon: Gift, color: 'mint', emoji: '🎁' },
  { name: 'Congratulations', note: 'Their moment, beautifully', icon: Star, color: 'butter', emoji: '✨' },
  { name: 'Friendship', note: 'For your favourite person', icon: Music2, color: 'blue', emoji: '🫶' },
];
const themes = ['Peachy glow', 'Midnight love', 'Garden party', 'Minimal muse'];

export default function App() {
  const [selected, setSelected] = useState('Birthday');
  const [showCreator, setShowCreator] = useState(false);
  const [name, setName] = useState('');
  const [message, setMessage] = useState('');
  const [theme, setTheme] = useState(themes[0]);
  const [created, setCreated] = useState(false);
  const start = (occasion) => { setSelected(occasion); setShowCreator(true); setCreated(false); };
  return <div className="app-shell">
    <nav className="navbar">
      <a className="brand" href="#"><span className="brand-mark"><Heart size={17} fill="currentColor"/></span> momento<span className="brand-dot">.</span></a>
      <div className="nav-links"><a href="#how">How it works</a><a href="#occasions">Occasions</a></div>
      <button className="nav-cta" onClick={() => start('Birthday')}>Create a page <ArrowUpRight size={16}/></button>
    </nav>
    <main>
      <section className="hero">
        <div className="hero-copy">
          <div className="eyebrow"><Sparkles size={14}/> LITTLE PAGES, BIG FEELINGS</div>
          <h1>Make someone<br/>feel <em>extra</em> special.</h1>
          <p className="hero-text">Turn your words, memories and little moments into a beautiful page they'll never forget.</p>
          <div className="hero-actions"><button className="primary-btn" onClick={() => start('Birthday')}>Create your page <ArrowUpRight size={17}/></button><a className="text-link" href="#occasions">Explore occasions <ChevronRight size={16}/></a></div>
          <div className="trust-line"><div className="avatar-stack"><span>🌸</span><span>💌</span><span>✨</span></div><span>Made with love, shared in a link</span></div>
        </div>
        <div className="hero-art" aria-label="Decorative preview of a digital greeting page">
          <div className="float-sticker sticker-one">made with ♡</div><div className="float-sticker sticker-two">a little surprise</div>
          <div className="preview-card">
            <div className="preview-top"><span>YOUR LITTLE CORNER OF THE INTERNET</span><span className="tiny-heart">♥</span></div>
            <div className="preview-photo"><div className="photo-sun"></div><div className="photo-hill hill-a"></div><div className="photo-hill hill-b"></div><span className="photo-caption">somewhere<br/>in our memories</span></div>
            <div className="preview-content"><span className="script-label">for someone wonderful</span><h2>Happy<br/><i>Birthday!</i></h2><p>Today is all about you.<br/>And that's my favourite thing.</p><div className="preview-footer"><span>♡ with all my heart</span><span>01 / 01</span></div></div>
          </div>
          <div className="sparkle s-one">✦</div><div className="sparkle s-two">✧</div><div className="sparkle s-three">✳</div>
        </div>
      </section>
      <section className="occasion-section" id="occasions">
        <div className="section-heading"><div><span className="eyebrow">WHAT ARE WE CELEBRATING?</span><h2>There's a page for <em>that.</em></h2></div><p>Choose a feeling. We'll help you<br/>turn it into something lovely.</p></div>
        <div className="occasion-grid">{occasions.map(({name,note,icon:Icon,color,emoji})=><button className={`occasion-card ${color}`} key={name} onClick={()=>start(name)}><span className="occasion-icon"><Icon size={21}/></span><span className="occasion-emoji">{emoji}</span><span className="occasion-name">{name}</span><span className="occasion-note">{note}</span><span className="card-arrow"><ArrowUpRight size={16}/></span></button>)}</div>
      </section>
      <section className="how-section" id="how"><div className="how-title"><span className="eyebrow">NO DESIGN SKILLS NEEDED</span><h2>Three little steps.<br/><em>One lovely surprise.</em></h2></div><div className="steps"><div className="step"><span className="step-number">01</span><div className="step-icon"><WandSparkles/></div><h3>Pick your vibe</h3><p>Choose an occasion and a theme that feels just right.</p></div><div className="step"><span className="step-number">02</span><div className="step-icon"><ImagePlus/></div><h3>Add your magic</h3><p>Write a note, add memories and make it yours.</p></div><div className="step"><span className="step-number">03</span><div className="step-icon"><Heart/></div><h3>Send the love</h3><p>Preview your page and share your special link.</p></div></div></section>
      <section className="closing"><div><span className="eyebrow">YOUR NEXT LITTLE MASTERPIECE</span><h2>Make a moment<br/>they can <em>keep.</em></h2></div><button className="primary-btn" onClick={()=>start('Birthday')}>Let's make one <ArrowUpRight size={17}/></button><span className="closing-doodle">♡</span></section>
    </main>
    <footer><a className="brand" href="#"><span className="brand-mark"><Heart size={15} fill="currentColor"/></span> momento<span className="brand-dot">.</span></a><span>Made for the moments that matter.</span><span>© 2026 Momento</span></footer>
    {showCreator && <div className="modal-backdrop" onClick={()=>setShowCreator(false)}><div className="creator-modal" onClick={e=>e.stopPropagation()}><button className="close-modal" onClick={()=>setShowCreator(false)}><X size={20}/></button>{!created?<><div className="modal-heading"><span className="eyebrow"><Sparkles size={13}/> YOUR PAGE STARTS HERE</span><h2>A little page for<br/><em>{selected.toLowerCase()}.</em></h2><p>Make it personal. Make it unforgettable.</p></div><form onSubmit={e=>{e.preventDefault();setCreated(true)}}><label>Who is this page for?<input value={name} onChange={e=>setName(e.target.value)} placeholder="Their lovely name" required/></label><label>Your message<textarea value={message} onChange={e=>setMessage(e.target.value)} placeholder="Write something from the heart..." rows="3" required/></label><label>Choose a mood<select value={theme} onChange={e=>setTheme(e.target.value)}>{themes.map(t=><option key={t}>{t}</option>)}</select></label><button className="primary-btn form-submit" type="submit">Preview my page <ArrowUpRight size={17}/></button></form></>:<div className="created-preview"><span className="preview-emoji">{occasions.find(o=>o.name===selected)?.emoji||'💌'}</span><span className="script-label">a little something for</span><h2>{name}</h2><p className="created-message">{message}</p><span className="theme-pill">{theme}</span><p className="prototype-note">Your page preview is ready! Saving and shareable-link features will connect to the Spring Boot backend in the next integration step.</p><button className="primary-btn" onClick={()=>{setCreated(false)}}>Edit my page</button></div>}</div></div>}
  </div>;
}