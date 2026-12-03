/**
 * ============================================================
 * mock-data.js â€” TEMPORARY MOCK DATA (Phase 1, aligned to
 * the real backend PageResponse contract in Phase 3 prep)
 * Owner: Member 4 â€” Creator Dashboard
 *
 * !! MOCK MODE !!
 * This dataset exists ONLY because the backend is not yet
 * merged into this branch. It is never sent to, or persisted
 * in, any database. All operations mutate this in-browser
 * array ONLY and are lost on reload.
 *
 * Shape mirrors Member 2's verified PageResponse DTO:
 *   id, slug, title, occasionType (BIRTHDAY|ANNIVERSARY),
 *   recipientName, senderName, message, eventDate,
 *   language (EN|HI|HINGLISH), status (DRAFT|PUBLISHED),
 *   qrCodeUrl, shareUrl, createdAt, templateCode,
 *   templateName, viewCount
 * ============================================================
 */
(function (global) {
  'use strict';

  const MOCK_LATENCY_MS = 350;

  const CREATOR_PROFILE = {
    id: 1,
    name: 'Asha Perera',
    email: 'asha.perera@example.com',
    createdAt: '2025-01-12T09:30:00'
  };

  let MOCK_OCCASIONS = [
    {
      id: 101, slug: 'nuwan-30th-birthday-a1b2c3',
      title: "Nuwan's 30th Birthday", occasionType: 'BIRTHDAY',
      recipientName: 'Nuwan Fernando', senderName: 'Asha Perera',
      message: 'Happy 30th, Nuwan! Hope your day is as great as you are.',
      eventDate: '2025-04-12', language: 'EN',
      status: 'PUBLISHED', qrCodeUrl: '/uploads/qr/nuwan-30th-birthday-a1b2c3.png',
      shareUrl: 'http://localhost:8080/p/nuwan-30th-birthday-a1b2c3',
      createdAt: '2025-02-03T10:15:30', updatedAt: '2025-02-04T09:00:00',
      publishedAt: '2025-02-04T09:00:00',
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'classic-celebration', templateName: 'Classic Celebration',
      viewCount: 412
    },
    {
      id: 102, slug: 'sandal-malith-anniversary-d4e5f6',
      title: 'Sandal & Malith Anniversary', occasionType: 'ANNIVERSARY',
      recipientName: 'Sandal & Malith', senderName: 'The Family',
      message: 'Ten wonderful years together. Happy anniversary!',
      eventDate: '2025-05-02', language: 'EN',
      status: 'PUBLISHED', qrCodeUrl: '/uploads/qr/sandal-malith-anniversary-d4e5f6.png',
      shareUrl: 'http://localhost:8080/p/sandal-malith-anniversary-d4e5f6',
      createdAt: '2025-02-10T14:22:00', updatedAt: '2025-02-11T08:30:00',
      publishedAt: '2025-02-11T08:30:00',
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'polaroid-memories', templateName: 'Polaroid Memories',
      viewCount: 1284
    },
    {
      id: 103, slug: 'achini-anniversary-g7h8i9',
      title: 'Achini Retirement Celebration', occasionType: 'ANNIVERSARY',
      recipientName: 'Achini Silva', senderName: 'Team Delta',
      message: 'Thank you for 25 amazing years. Enjoy retirement!',
      eventDate: '2025-06-20', language: 'EN',
      status: 'DRAFT', qrCodeUrl: null,
      shareUrl: 'http://localhost:8080/p/achini-anniversary-g7h8i9',
      createdAt: '2025-02-18T11:05:00', updatedAt: '2025-02-18T11:05:00',
      publishedAt: null,
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'polaroid-memories', templateName: 'Polaroid Memories',
      viewCount: 0
    },
    {
      id: 104, slug: 'kasun-birthday-j1k2l3',
      title: "Kasun's 21st Birthday", occasionType: 'BIRTHDAY',
      recipientName: 'Kasun Rathnayake', senderName: 'Uni Friends',
      message: 'Officially 21! Lets celebrate properly this time.',
      eventDate: '2025-07-01', language: 'HINGLISH',
      status: 'DRAFT', qrCodeUrl: null,
      shareUrl: 'http://localhost:8080/p/kasun-birthday-j1k2l3',
      createdAt: '2025-02-25T16:40:00', updatedAt: '2025-02-25T16:40:00',
      publishedAt: null,
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'classic-celebration', templateName: 'Classic Celebration',
      viewCount: 0
    },
    {
      id: 105, slug: 'ravi-anniversary-m4n5o6',
      title: 'Ravi & Menaka 40th Anniversary', occasionType: 'ANNIVERSARY',
      recipientName: 'Ravi & Menaka', senderName: 'Their Children',
      message: 'Forty years of love and laughter. Congratulations Amma & Thaththa.',
      eventDate: '2025-08-15', language: 'HI',
      status: 'PUBLISHED', qrCodeUrl: '/uploads/qr/ravi-anniversary-m4n5o6.png',
      shareUrl: 'http://localhost:8080/p/ravi-anniversary-m4n5o6',
      createdAt: '2025-03-01T09:12:00', updatedAt: '2025-03-02T10:00:00',
      publishedAt: '2025-03-02T10:00:00',
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'minimal-elegance', templateName: 'Minimal Elegance',
      viewCount: 377
    },
    {
      id: 106, slug: 'dilini-birthday-p7q8r9',
      title: "Dilini's Sweet Sixteen", occasionType: 'BIRTHDAY',
      recipientName: 'Dilini Jayawardena', senderName: 'Amma & Thaththa',
      message: 'Sixteen candles and all our love. Happy birthday, darling!',
      eventDate: '2025-09-10', language: 'EN',
      status: 'DRAFT', qrCodeUrl: null,
      shareUrl: 'http://localhost:8080/p/dilini-birthday-p7q8r9',
      createdAt: '2025-03-05T13:55:00', updatedAt: '2025-03-05T13:55:00',
      publishedAt: null,
      creatorId: 1, creatorName: 'Asha Perera', creatorEmail: CREATOR_PROFILE.email,
      templateCode: 'classic-celebration', templateName: 'Classic Celebration',
      viewCount: 0
    }
  ];

  const MockData = {
    LATENCY: MOCK_LATENCY_MS,

    getCreatorProfile() { return CREATOR_PROFILE; },

    all() { return MOCK_OCCASIONS; },

    snapshot() { return JSON.parse(JSON.stringify(MOCK_OCCASIONS)); },

    find(id) { return MOCK_OCCASIONS.find(function (o) { return o.id === id; }); },

    nextId() {
      return MOCK_OCCASIONS.reduce(function (m, o) { return Math.max(m, o.id); }, 100) + 1;
    },

    add(occasion) { MOCK_OCCASIONS.push(occasion); return occasion; },

    remove(id) {
      const before = MOCK_OCCASIONS.length;
      MOCK_OCCASIONS = MOCK_OCCASIONS.filter(function (o) { return o.id !== id; });
      return MOCK_OCCASIONS.length < before;
    }
  };

  global.MockData = MockData;
})(window);
