import { create } from 'zustand';

interface UIState {
  isSidebarOpen: boolean;
  isCommandPaletteOpen: boolean;
  isAuthModalOpen: boolean;
  authModalTab: 'login' | 'register';
  activeTagFilter: string | null;
  activeFeedTab: string;
  theme: 'dark';

  toggleSidebar: () => void;
  setSidebarOpen: (open: boolean) => void;
  openCommandPalette: () => void;
  closeCommandPalette: () => void;
  openAuthModal: (tab?: 'login' | 'register') => void;
  closeAuthModal: () => void;
  setActiveTagFilter: (tag: string | null) => void;
  setActiveFeedTab: (tab: string) => void;
}

export const useUIStore = create<UIState>((set) => ({
  isSidebarOpen: false, // For mobile drawer
  isCommandPaletteOpen: false,
  isAuthModalOpen: false,
  authModalTab: 'login',
  activeTagFilter: null,
  activeFeedTab: 'hot',
  theme: 'dark',

  toggleSidebar: () => set((state) => ({ isSidebarOpen: !state.isSidebarOpen })),
  setSidebarOpen: (open) => set({ isSidebarOpen: open }),
  openCommandPalette: () => set({ isCommandPaletteOpen: true }),
  closeCommandPalette: () => set({ isCommandPaletteOpen: false }),
  openAuthModal: (tab = 'login') => set({ isAuthModalOpen: true, authModalTab: tab }),
  closeAuthModal: () => set({ isAuthModalOpen: false }),
  setActiveTagFilter: (tag) => set({ activeTagFilter: tag }),
  setActiveFeedTab: (tab) => set({ activeFeedTab: tab }),
}));
