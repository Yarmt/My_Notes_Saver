import { useState, useEffect } from 'react';
import { foldersApi } from '@/lib/api';
import { useAuth } from './useAuth';
import { toast } from 'sonner';

export interface Folder {
  id: string;
  user_id: string;
  name: string;
  icon: string;
  color: string;
  sort_order: number;
  created_at: string;
  updated_at: string;
}

export function useFolders() {
  const { user } = useAuth();
  const [folders, setFolders] = useState<Folder[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchFolders = async () => {
    if (!user) {
      console.log('No user, clearing folders');
      setFolders([]);
      setLoading(false);
      return;
    }

    try {
      console.log('Fetching folders for user:', user.id);
      const data = await foldersApi.getAll();
      console.log('Fetched folders:', data);
      setFolders(data || []);
    } catch (error) {
      console.error('Error fetching folders:', error);
      toast.error('Ошибка загрузки папок');
      setFolders([]); // Очищаем папки при ошибке
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchFolders();
  }, [user]);

  const createFolder = async (name: string, icon: string = '📁', color: string = '#0088cc') => {
    if (!user) {
      console.error('No user found when creating folder');
      return null;
    }

    try {
      console.log('Creating folder:', { name, icon, color });
      const data = await foldersApi.create({
        name,
        icon,
        color,
      });

      console.log('Folder created successfully:', data);

      // Просто перезагружаем все папки с сервера
      await fetchFolders();

      toast.success('Папка создана');
      return data;
    } catch (error) {
      console.error('Error creating folder:', error);
      toast.error(`Ошибка создания папки: ${error instanceof Error ? error.message : 'Неизвестная ошибка'}`);
      return null;
    }
  };

  const updateFolder = async (id: string, updates: Partial<Pick<Folder, 'name' | 'icon' | 'color'>>) => {
    try {
      const data = await foldersApi.update(id, updates);
      setFolders(prev => prev.map(f => f.id === id ? data : f));
      toast.success('Папка обновлена');
      return data;
    } catch (error) {
      console.error('Error updating folder:', error);
      toast.error('Ошибка обновления папки');
      return null;
    }
  };

  const deleteFolder = async (id: string) => {
    try {
      await foldersApi.delete(id);
      setFolders(prev => prev.filter(f => f.id !== id));
      toast.success('Папка удалена');
      return true;
    } catch (error) {
      console.error('Error deleting folder:', error);
      toast.error('Ошибка удаления папки');
      return false;
    }
  };

  return {
    folders,
    loading,
    createFolder,
    updateFolder,
    deleteFolder,
    refetch: fetchFolders,
  };
}
