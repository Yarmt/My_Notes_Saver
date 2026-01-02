import { useState, useEffect, useCallback } from 'react';
import { groupsApi } from '@/lib/api';
import { useAuth } from './useAuth';
import { toast } from 'sonner';

export interface Group {
  id: string;
  user_id: string;
  folder_id: string | null;
  name: string;
  description: string | null;
  icon: string;
  color: string;
  sort_order: number;
  created_at: string;
  updated_at: string;
}

export function useGroups() {
  const { user, loading: authLoading } = useAuth();
  const [groups, setGroups] = useState<Group[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchGroups = useCallback(async () => {
    if (!user) {
      console.log('No user, clearing groups');
      setGroups([]);
      setLoading(false);
      return;
    }

    try {
      console.log('Fetching groups for user:', user.id);
      const data = await groupsApi.getAll();
      console.log('Fetched groups:', data);
      setGroups(data || []);
    } catch (error) {
      console.error('Error fetching groups:', error);
      toast.error('Ошибка загрузки групп');
      setGroups([]); // Очищаем группы при ошибке
    } finally {
      setLoading(false);
    }
  }, [user]);

  useEffect(() => {
    // Only fetch groups when auth is not loading
    if (!authLoading) {
      fetchGroups();
    }
  }, [authLoading, fetchGroups]);

  const createGroup = async (
    name: string,
    folderId: string | null = null,
    icon: string = '📓',
    color: string = '#0088cc',
    description: string = ''
  ) => {
    if (!user) {
      console.error('No user found when creating group');
      return null;
    }

    try {
      console.log('Creating group:', { name, folderId, icon, color, description });
      const data = await groupsApi.create({
        name,
        folderId,
        icon,
        color,
        description,
      });

      console.log('Group created successfully:', data);

      // Просто перезагружаем все группы с сервера
      await fetchGroups();

      toast.success('Группа создана');
      return data;
    } catch (error) {
      console.error('Error creating group:', error);
      toast.error(`Ошибка создания группы: ${error instanceof Error ? error.message : 'Неизвестная ошибка'}`);
      return null;
    }
  };

  const updateGroup = async (id: string, updates: Partial<Pick<Group, 'name' | 'icon' | 'color' | 'description' | 'folder_id'>>) => {
    try {
      const data = await groupsApi.update(id, {
        name: updates.name,
        icon: updates.icon,
        color: updates.color,
        description: updates.description,
        folderId: updates.folder_id,
      });
      setGroups(prev => prev.map(g => g.id === id ? data : g));
      toast.success('Группа обновлена');
      return data;
    } catch (error) {
      console.error('Error updating group:', error);
      toast.error('Ошибка обновления группы');
      return null;
    }
  };

  const deleteGroup = async (id: string) => {
    try {
      await groupsApi.delete(id);
      setGroups(prev => prev.filter(g => g.id !== id));
      toast.success('Группа удалена');
      return true;
    } catch (error) {
      console.error('Error deleting group:', error);
      toast.error('Ошибка удаления группы');
      return false;
    }
  };

  const getGroup = (id: string) => groups.find(g => g.id === id);

  return {
    groups,
    loading,
    createGroup,
    updateGroup,
    deleteGroup,
    getGroup,
    refetch: fetchGroups,
  };
}
