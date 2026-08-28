"use client";

import { useState, useEffect } from "react";
import "./Carousel.css";

// No HTML original esse carrossel era controlado pelo bootstrap.bundle.js
// (data-bs-target, data-bs-slide-to...). Em React não precisamos da lib de JS
// do Bootstrap: guardamos só o índice do slide atual em um useState.
export default function Carousel({ slides }) {
  const [indiceAtual, setIndiceAtual] = useState(0);

  function slideAnterior() {
    setIndiceAtual((i) => (i === 0 ? slides.length - 1 : i - 1));
  }

  function proximoSlide() {
    setIndiceAtual((i) => (i === slides.length - 1 ? 0 : i + 1));
  }

  // Autoplay: troca de slide sozinho a cada 5s, do mesmo jeito que o
  // bootstrap.bundle.js fazia no HTML original (data-bs-ride="carousel").
  useEffect(() => {
    const intervalo = setInterval(() => {
      proximoSlide();
    }, 5000);
    return () => clearInterval(intervalo);
  }, [indiceAtual]);

  return (
    <section className="carousel">
      <div className="carousel-indicators">
        {slides.map((_, i) => (
          <button
            key={i}
            type="button"
            className={i === indiceAtual ? "active" : ""}
            onClick={() => setIndiceAtual(i)}
            aria-label={`Ir para slide ${i + 1}`}
          />
        ))}
      </div>

      <div className="carousel-inner">
        <div
          className="carousel-track"
          style={{ transform: `translateX(-${indiceAtual * 100}%)` }}
        >
          {slides.map((slide) => (
            <div className="carousel-item" key={slide.src}>
              <img src={slide.src} alt={slide.alt} className="d-block w-100" />
            </div>
          ))}
        </div>
      </div>

      <button className="carousel-control-prev" type="button" onClick={slideAnterior}>
        <i className="bi bi-chevron-left" aria-hidden="true"></i>
      </button>
      <button className="carousel-control-next" type="button" onClick={proximoSlide}>
        <i className="bi bi-chevron-right" aria-hidden="true"></i>
      </button>
    </section>
  );
}
