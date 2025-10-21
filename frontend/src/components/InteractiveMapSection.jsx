import React, { useState, useEffect, useRef } from 'react';
import '../styles/InteractiveMapSection.css';
import regionsData from '../data/regionsData.json';
import mapFeaturesData from '../data/mapFeaturesData.json';

const InteractiveMapSection = () => {
  const [selectedRegion, setSelectedRegion] = useState(null);
  const [isMapExpanded, setIsMapExpanded] = useState(false);
  const [isMapLoaded, setIsMapLoaded] = useState(false);
  const [mapError, setMapError] = useState(null);
  const [activeRoute, setActiveRoute] = useState('all');
  const mapRef = useRef(null);
  const yandexMapRef = useRef(null);
  const markersRef = useRef([]);
  const routeLinesRef = useRef([]);

  // 🎯 Выбираем только ТОП достопримечательности (без дубликатов)
  const topDestinations = [
    'almaty',
    'mangystau', 
    'east-kazakhstan',
    'kolsai-lakes',
    'charyn-canyon',
    'boszhira',
    'lake-kaindy',
    'altai-mountains',
    'singing-dune',
    'mausoleum-khoja-ahmed',
    'borovoe',
    'kokshetau-park'
  ];

  // 🗺️ Туристические маршруты
  const routes = {
    mountain: {
      name: 'Горные маршруты',
      color: '#2E7D32',
      points: ['almaty', 'kolsai-lakes', 'lake-kaindy', 'charyn-canyon']
    },
    desert: {
      name: 'Пустынные тропы', 
      color: '#D84315',
      points: ['mangystau', 'boszhira', 'singing-dune']
    },
    nature: {
      name: 'Природные парки',
      color: '#1976D2',
      points: ['borovoe', 'kokshetau-park', 'east-kazakhstan', 'altai-mountains']
    },
    cultural: {
      name: 'Культурное наследие',
      color: '#8B4513',
      points: ['mausoleum-khoja-ahmed']
    }
  };

  // Initialize Yandex Map
  useEffect(() => {
    if (!window.ymaps) {
      const loadingTimeout = setTimeout(() => {
        if (!window.ymaps) {
          setMapError("Не удалось загрузить карты Яндекс. Проверьте подключение к интернету.");
        }
      }, 5000);

      const checkForYmaps = setInterval(() => {
        if (window.ymaps) {
          clearTimeout(loadingTimeout);
          clearInterval(checkForYmaps);
          initMap();
        }
      }, 500);

      return () => {
        clearTimeout(loadingTimeout);
        clearInterval(checkForYmaps);
      };
    } else {
      initMap();
    }

    function initMap() {
      window.ymaps.ready(() => {
        try {
          if (mapRef.current && !yandexMapRef.current) {
          
            const map = new window.ymaps.Map(mapRef.current, {
              center: [48.005, 66.923],
              zoom: 5,
              controls: ['zoomControl', 'fullscreenControl']
            });

            // 🎨 Создаем линии маршрутов
            Object.entries(routes).forEach(([routeKey, routeData]) => {
              const routeCoordinates = [];
              
              routeData.points.forEach(placeId => {
                const place = regionsData.find(r => r.id === placeId);
                if (place && place.coordinates) {
                  routeCoordinates.push(place.coordinates);
                }
              });

              if (routeCoordinates.length >= 2) {
                const polyline = new window.ymaps.Polyline(
                  routeCoordinates,
                  {
                    hintContent: routeData.name
                  },
                  {
                    strokeColor: routeData.color,
                    strokeWidth: 5,
                    strokeOpacity: 0.7,
                    strokeStyle: '10 5' // Пунктир
                  }
                );

                map.geoObjects.add(polyline);
                routeLinesRef.current.push({ key: routeKey, line: polyline });
              }
            });

            // 📍 Создаем маркеры только для топовых мест
            const filteredRegions = regionsData.filter(r => 
              topDestinations.includes(r.id)
            );

            markersRef.current = filteredRegions.map((region, index) => {
              // Определяем цвет маркера по типу маршрута
              let markerColor = '#FF6B6B';
              Object.entries(routes).forEach(([key, route]) => {
                if (route.points.includes(region.id)) {
                  markerColor = route.color;
                }
              });

              const marker = new window.ymaps.Placemark(
                region.coordinates,
                {
                  hintContent: region.name,
                  balloonContent: `
                    <div style="padding: 15px; max-width: 280px; font-family: Arial, sans-serif;">
                      <h3 style="margin: 0 0 10px 0; color: ${markerColor}; font-size: 18px;">
                        ${region.name}
                      </h3>
                      <p style="margin: 0; color: #555; font-size: 14px; line-height: 1.6;">
                        ${region.description}
                      </p>
                    </div>
                  `
                },
                {
                  preset: 'islands#circleIcon',
                  iconColor: markerColor
                }
              );

              marker.events.add('click', () => {
                setSelectedRegion(region.id);
              });

              map.geoObjects.add(marker);
              return { id: region.id, marker };
            });

            yandexMapRef.current = map;
            setIsMapLoaded(true);
          }
        } catch (error) {
          console.error("Error initializing Yandex Map:", error);
          setMapError("Произошла ошибка при инициализации карты.");
        }
      });
    }

    return () => {
      if (yandexMapRef.current) {
        yandexMapRef.current.destroy();
        yandexMapRef.current = null;
      }
    };
  }, []);

  // Фильтрация маршрутов
  const filterRoutes = (routeKey) => {
    setActiveRoute(routeKey);
    
    if (!yandexMapRef.current) return;

    routeLinesRef.current.forEach(({ key, line }) => {
      if (routeKey === 'all' || key === routeKey) {
        line.options.set('strokeOpacity', 0.7);
        line.options.set('strokeWidth', 5);
      } else {
        line.options.set('strokeOpacity', 0.2);
        line.options.set('strokeWidth', 3);
      }
    });

    // Подсвечиваем маркеры выбранного маршрута
    markersRef.current.forEach(({ id, marker }) => {
      let isInRoute = false;
      
      if (routeKey === 'all') {
        isInRoute = true;
      } else if (routes[routeKey]) {
        isInRoute = routes[routeKey].points.includes(id);
      }

      if (isInRoute) {
        marker.options.set('opacity', 1);
      } else {
        marker.options.set('opacity', 0.3);
      }
    });
  };

  // Update markers when selected region changes
  useEffect(() => {
    if (yandexMapRef.current && markersRef.current.length > 0) {
      const selectedRegionData = regionsData.find(r => r.id === selectedRegion);
      
      if (selectedRegionData) {
        yandexMapRef.current.setCenter(selectedRegionData.coordinates, 8, {
          duration: 500,
          timingFunction: 'ease-in-out'
        });
      }
    }
  }, [selectedRegion]);

  useEffect(() => {
    if (yandexMapRef.current) {
      yandexMapRef.current.container.fitToViewport();
    }
  }, [isMapExpanded]);

  return (
    <section className="interactive-map" id='interactive-map'>
      <div className="section-container">
        <h2>Исследуйте Казахстан</h2>
        <p className="section-description">
          Интерактивная карта с туристическими маршрутами по самым красивым местам
        </p>

        {/* Фильтры маршрутов */}
        {isMapLoaded && (
          <div style={{
            display: 'flex',
            gap: '10px',
            marginBottom: '20px',
            flexWrap: 'wrap',
            justifyContent: 'center'
          }}>
            <button
              onClick={() => filterRoutes('all')}
              style={{
                padding: '10px 20px',
                borderRadius: '25px',
                border: activeRoute === 'all' ? '2px solid #2E7D32' : '2px solid #ddd',
                background: activeRoute === 'all' ? '#2E7D32' : 'white',
                color: activeRoute === 'all' ? 'white' : '#333',
                cursor: 'pointer',
                fontSize: '14px',
                fontWeight: '500',
                transition: 'all 0.3s'
              }}
            >
              🗺️ Все маршруты
            </button>
            {Object.entries(routes).map(([key, route]) => (
              <button
                key={key}
                onClick={() => filterRoutes(key)}
                style={{
                  padding: '10px 20px',
                  borderRadius: '25px',
                  border: activeRoute === key ? `2px solid ${route.color}` : '2px solid #ddd',
                  background: activeRoute === key ? route.color : 'white',
                  color: activeRoute === key ? 'white' : '#333',
                  cursor: 'pointer',
                  fontSize: '14px',
                  fontWeight: '500',
                  transition: 'all 0.3s'
                }}
              >
                {route.name}
              </button>
            ))}
          </div>
        )}

        <div className={`map-container ${isMapExpanded ? 'expanded' : ''}`}>
          <div className="map-wrapper" ref={mapRef}>
            {!isMapLoaded && !mapError && (
              <div className="map-loading">
                <div className="loading-spinner"></div>
                <p>Загрузка карты...</p>
              </div>
            )}
            
            {mapError && (
              <div className="map-error">
                <i className="fas fa-exclamation-triangle"></i>
                <p>{mapError}</p>
                <button 
                  className="btn btn-outline"
                  onClick={() => window.location.reload()}
                >
                  Попробовать снова
                </button>
              </div>
            )}
          </div>
        </div>

        <div className="map-features">
          {mapFeaturesData.map((feature, index) => (
            <div key={index} className="feature">
              <i className={feature.icon}></i>
              <h4>{feature.title}</h4>
              <p>{feature.description}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
};

export default InteractiveMapSection;