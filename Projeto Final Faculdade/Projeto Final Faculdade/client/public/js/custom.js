import React, { useEffect, useState } from 'react';
import Slider from '@mui/material/Slider';
import { Tooltip } from 'react-tooltip';
import Marquee from 'react-fast-marquee';
import Lightbox from 'react-image-lightbox';
import 'react-image-lightbox/style.css';
import SliderCarousel from 'react-slick';

// Example back-to-top button component
function BackToTop() {
  const [showButton, setShowButton] = useState(false);

  useEffect(() => {
    const handleScroll = () => setShowButton(window.scrollY > 100);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  return showButton ? (
    <button
      onClick={() => window.scrollTo({ top: 0, behavior: 'smooth' })}
      style={{ position: 'fixed', bottom: 20, right: 20 }}
    >
      Back to Top
    </button>
  ) : null;
}

// Example slider range component
function PriceRangeSlider() {
  const [range, setRange] = useState([1000, 3000]);

  return (
    <div style={{ width: 300, margin: '2rem auto' }}>
      <Slider
        value={range}
        onChange={(e, newValue) => setRange(newValue)}
        valueLabelDisplay="auto"
        min={0}
        max={4000}
      />
      <div style={{ textAlign: 'center' }}>
        ${range[0]} - ${range[1]}
      </div>
    </div>
  );
}

// Example fixed menu effect
function useStickyHeader() {
  const [isSticky, setSticky] = useState(false);

  useEffect(() => {
    const handleScroll = () => setSticky(window.scrollY > 50);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  return isSticky;
}

function AppLayout() {
  const isSticky = useStickyHeader();

  return (
    <div>
      <header className={`main-header ${isSticky ? 'fixed-menu' : ''}`}>
        {/* Header content */}
      </header>

      {/* Other components */}
      <BackToTop />
      <PriceRangeSlider />

      {/* Marquee Example */}
      <Marquee speed={60}>Special offers and discounts available now!</Marquee>

      {/* Tooltip Example */}
      <div data-tip="Tooltip text here">
        <Tooltip place="top" type="dark" effect="float" />
        Hover me for tooltip
      </div>

      {/* Placeholder for carousels, galleries, etc. */}
    </div>
  );
}

export default AppLayout;