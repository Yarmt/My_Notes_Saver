import { createClient } from '@supabase/supabase-js';

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL || 'https://ldcmvkjimsxyadtwilpi.supabase.co';
const supabaseKey = import.meta.env.VITE_SUPABASE_ANON_KEY || 'sb_publishable_LyAzLoHTZK28573VWQeu3g_3ohieo0w';

if (!supabaseUrl || !supabaseKey) {
  throw new Error('Missing Supabase environment variables. Please check your .env file.');
}

export const supabase = createClient(supabaseUrl, supabaseKey, {
  auth: {
    autoRefreshToken: true,
    persistSession: true,
    detectSessionInUrl: true,
  },
});

// Local storage keys
const STORAGE_KEYS = {
  USER: 'notehub_user',
  GROUPS: 'notehub_groups',
  FOLDERS: 'notehub_folders',
  NOTES: 'notehub_notes',
};

// Helper functions for localStorage
const getFromStorage = (key: string) => {
  try {
    const item = localStorage.getItem(key);
    return item ? JSON.parse(item) : null;
  } catch {
    return null;
  }
};

const saveToStorage = (key: string, data: any) => {
  try {
    localStorage.setItem(key, JSON.stringify(data));
  } catch (error) {
    console.error('Failed to save to localStorage:', error);
  }
};

// Authentication API - simplified local version
export const authApi = {
  login: async (email: string, password: string) => {
    // Simulate login - create a fake user
    const user = {
      id: `user_${Date.now()}`,
      email,
      user_metadata: { full_name: email.split('@')[0] }
    };

    saveToStorage(STORAGE_KEYS.USER, user);
    return { token: 'fake_token', user };
  },

  register: async (email: string, password: string, fullName?: string) => {
    // Simulate registration - create a fake user
    const user = {
      id: `user_${Date.now()}`,
      email,
      user_metadata: { full_name: fullName || email.split('@')[0] }
    };

    saveToStorage(STORAGE_KEYS.USER, user);
    return { token: 'fake_token', user };
  },

  googleLogin: async () => {
    throw new Error('Google login not available in offline mode');
  },

  logout: async () => {
    localStorage.removeItem(STORAGE_KEYS.USER);
  },

  getProfile: async () => {
    // Return stored user data or null
    return getFromStorage(STORAGE_KEYS.USER);
  },

  refreshToken: async () => {
    return { token: 'fake_token' };
  },
};

// Folders API - localStorage version
export const foldersApi = {
  getAll: async () => {
    const folders = getFromStorage(STORAGE_KEYS.FOLDERS) || [];
    return folders.sort((a: any, b: any) => a.sort_order - b.sort_order);
  },

  create: async (data: { name: string; icon?: string; color?: string }) => {
    const user = getFromStorage(STORAGE_KEYS.USER);
    if (!user) throw new Error('User not authenticated');

    const folders = await foldersApi.getAll();
    const newFolder = {
      id: `folder_${Date.now()}`,
      user_id: user.id,
      name: data.name,
      icon: data.icon || '📁',
      color: data.color || '#0088cc',
      sort_order: folders.length,
      created_at: new Date().toISOString(),
      updated_at: new Date().toISOString(),
    };

    folders.push(newFolder);
    saveToStorage(STORAGE_KEYS.FOLDERS, folders);
    return newFolder;
  },

  update: async (id: string, data: Partial<{ name: string; icon: string; color: string }>) => {
    const folders = await foldersApi.getAll();
    const folderIndex = folders.findIndex((f: any) => f.id === id);

    if (folderIndex === -1) throw new Error('Folder not found');

    folders[folderIndex] = {
      ...folders[folderIndex],
      ...data,
      updated_at: new Date().toISOString(),
    };

    saveToStorage(STORAGE_KEYS.FOLDERS, folders);
    return folders[folderIndex];
  },

  delete: async (id: string) => {
    const folders = await foldersApi.getAll();
    const filteredFolders = folders.filter((f: any) => f.id !== id);
    saveToStorage(STORAGE_KEYS.FOLDERS, filteredFolders);
  },
};

// Groups API - localStorage version
export const groupsApi = {
  getAll: async () => {
    const groups = getFromStorage(STORAGE_KEYS.GROUPS) || [];
    const folders = getFromStorage(STORAGE_KEYS.FOLDERS) || [];

    // Add folder data to groups
    const groupsWithFolders = groups.map((group: any) => {
      const folder = folders.find((f: any) => f.id === group.folder_id);
      return {
        ...group,
        folders: folder ? { name: folder.name, icon: folder.icon, color: folder.color } : null,
      };
    });

    return groupsWithFolders.sort((a: any, b: any) => a.sort_order - b.sort_order);
  },

  create: async (data: {
    name: string;
    folderId?: string | null;
    icon?: string;
    color?: string;
    description?: string;
  }) => {
    const user = getFromStorage(STORAGE_KEYS.USER);
    if (!user) throw new Error('User not authenticated');

    const groups = await groupsApi.getAll();
    const newGroup = {
      id: `group_${Date.now()}`,
      user_id: user.id,
      name: data.name,
      folder_id: data.folderId || null,
      icon: data.icon || '📓',
      color: data.color || '#0088cc',
      description: data.description || null,
      sort_order: groups.length,
      created_at: new Date().toISOString(),
      updated_at: new Date().toISOString(),
    };

    groups.push(newGroup);
    saveToStorage(STORAGE_KEYS.GROUPS, groups);
    return newGroup;
  },

  update: async (id: string, data: Partial<{
    name: string;
    icon: string;
    color: string;
    description: string;
    folderId: string | null;
  }>) => {
    const groups = getFromStorage(STORAGE_KEYS.GROUPS) || [];
    const groupIndex = groups.findIndex((g: any) => g.id === id);

    if (groupIndex === -1) throw new Error('Group not found');

    groups[groupIndex] = {
      ...groups[groupIndex],
      ...(data.name !== undefined && { name: data.name }),
      ...(data.icon !== undefined && { icon: data.icon }),
      ...(data.color !== undefined && { color: data.color }),
      ...(data.description !== undefined && { description: data.description }),
      ...(data.folderId !== undefined && { folder_id: data.folderId }),
      updated_at: new Date().toISOString(),
    };

    saveToStorage(STORAGE_KEYS.GROUPS, groups);
    return groups[groupIndex];
  },

  delete: async (id: string) => {
    const groups = getFromStorage(STORAGE_KEYS.GROUPS) || [];
    const filteredGroups = groups.filter((g: any) => g.id !== id);
    saveToStorage(STORAGE_KEYS.GROUPS, filteredGroups);
  },
};

// Notes API - localStorage version
export const notesApi = {
  getByGroup: async (groupId: string) => {
    const notes = getFromStorage(STORAGE_KEYS.NOTES) || [];
    return notes
      .filter((note: any) => note.group_id === groupId)
      .sort((a: any, b: any) => new Date(b.created_at).getTime() - new Date(a.created_at).getTime());
  },

  create: async (data: {
    groupId: string;
    content: string;
    type?: string;
    fileUrl?: string;
    fileName?: string;
    linkUrl?: string;
    linkTitle?: string;
    linkDescription?: string;
    isScheduled?: boolean;
    scheduledAt?: string;
    scheduledType?: string;
  }) => {
    const user = getFromStorage(STORAGE_KEYS.USER);
    if (!user) throw new Error('User not authenticated');

    const notes = getFromStorage(STORAGE_KEYS.NOTES) || [];
    const newNote = {
      id: `note_${Date.now()}`,
      user_id: user.id,
      group_id: data.groupId,
      content: data.content,
      type: data.type || 'text',
      file_url: data.fileUrl || null,
      file_name: data.fileName || null,
      link_url: data.linkUrl || null,
      link_title: data.linkTitle || null,
      link_description: data.linkDescription || null,
      is_scheduled: data.isScheduled || false,
      scheduled_at: data.scheduledAt || null,
      scheduled_type: data.scheduledType || null,
      is_visible: true,
      created_at: new Date().toISOString(),
      updated_at: new Date().toISOString(),
    };

    notes.push(newNote);
    saveToStorage(STORAGE_KEYS.NOTES, notes);
    return newNote;
  },

  update: async (id: string, data: Partial<{ content: string; isVisible: boolean }>) => {
    const notes = getFromStorage(STORAGE_KEYS.NOTES) || [];
    const noteIndex = notes.findIndex((n: any) => n.id === id);

    if (noteIndex === -1) throw new Error('Note not found');

    notes[noteIndex] = {
      ...notes[noteIndex],
      ...(data.content !== undefined && { content: data.content }),
      ...(data.isVisible !== undefined && { is_visible: data.isVisible }),
      updated_at: new Date().toISOString(),
    };

    saveToStorage(STORAGE_KEYS.NOTES, notes);
    return notes[noteIndex];
  },

  delete: async (id: string) => {
    const notes = getFromStorage(STORAGE_KEYS.NOTES) || [];
    const filteredNotes = notes.filter((n: any) => n.id !== id);
    saveToStorage(STORAGE_KEYS.NOTES, filteredNotes);
  },
};

// Files API - localStorage version (simplified)
export const filesApi = {
  upload: async (file: File) => {
    const user = getFromStorage(STORAGE_KEYS.USER);
    if (!user) throw new Error('User not authenticated');

    // In offline mode, we'll just create a fake URL
    const fileName = `${user.id}/${Date.now()}_${file.name}`;
    const fakeUrl = `file://${fileName}`;

    return { url: fakeUrl, fileName };
  },

  getUrl: (fileId: string) => {
    return `file://${fileId}`;
  },
};

export default supabase;
