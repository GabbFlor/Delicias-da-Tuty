"use client";

import { Swiper, SwiperSlide } from "swiper/react";
import { Navigation, Pagination, Autoplay } from "swiper/modules";
import "swiper/css";
import "swiper/css/navigation";
import "swiper/css/pagination";
import "./LancamentosSwiper.css";

// Antes esse carrossel era iniciado via <script src="swiper-bundle.min.js"> +
// "new Swiper(...)" em lancamentos.js. A biblioteca swiper tem uma versão
// oficial para React (swiper/react) que faz exatamente a mesma coisa,
// só que como componente.
export default function LancamentosSwiper({ produtos }) {
  return (
    <Swiper
      modules={[Navigation, Pagination, Autoplay]}
      navigation
      pagination={{ clickable: true }}
      spaceBetween={50}
      slidesPerView={3}
      loop
      autoplay={{ delay: 3000, disableOnInteraction: false }}
      breakpoints={{
        0: { slidesPerView: 1 },
        768: { slidesPerView: 2 },
        992: { slidesPerView: 3 },
      }}
      className="mySwiper"
    >
      {produtos.map((produto) => (
        <SwiperSlide key={produto.id}>
          <div className="product-card">
            <img src={produto.imagem} alt={produto.titulo} />
            <div className="product-overlay">
            </div>
          </div>
        </SwiperSlide>
      ))}
    </Swiper>
  );
}
