import { useState, useEffect } from 'react';
import { notesApi } from '@/lib/api';
import { useAuth } from './useAuth';
import { toast } from 'sonner';

export interface Note {
  id: string;
  user_id: string;
  group_id: string;
  content: string | null;
  type: 'text' | 'image' | 'audio' | 'video' | 'file' | 'link';
  file_url: string | null;
  file_name: string | null;
  link_url: string | null;
  link_title: string | null;
  link_description: string | null;
  is_scheduled: boolean;
  scheduled_at: string | null;
  scheduled_type: 'reminder' | 'hidden' | 'both' | null;
  is_visible: boolean;
  created_at: string;
  updated_at: string;
}

export function useNotes(groupId: string | null) {
  const { user } = useAuth();
  const [notes, setNotes] = useState<Note[]>([]);
  const [loading, setLoading] = useState(true);

  const fetchNotes = async () => {
    if (!user || !groupId) {
      setNotes([]);
      setLoading(false);
      return;
    }

    try {
      const data = await notesApi.getByGroup(groupId);
      setNotes((data as Note[]) || []);
    } catch (error) {
      console.error('Error fetching notes:', error);
      toast.error('Ошибка загрузки заметок');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchNotes();
  }, [user, groupId]);

  const createNote = async (
    content: string,
    type: Note['type'] = 'text',
    options?: {
      file_url?: string;
      file_name?: string;
      link_url?: string;
      link_title?: string;
      link_description?: string;
      is_scheduled?: boolean;
      scheduled_at?: string;
      scheduled_type?: Note['scheduled_type'];
    }
  ) => {
    if (!user || !groupId) return null;

    const isHidden = options?.scheduled_type === 'hidden' || options?.scheduled_type === 'both';

    try {
      const data = await notesApi.create({
        groupId,
        content,
        type,
        fileUrl: options?.file_url,
        fileName: options?.file_name,
        linkUrl: options?.link_url,
        linkTitle: options?.link_title,
        linkDescription: options?.link_description,
        isScheduled: options?.is_scheduled || false,
        scheduledAt: options?.scheduled_at,
        scheduledType: options?.scheduled_type,
      });

      if (!isHidden) {
        setNotes(prev => [...prev, data as Note]);
      }

      if (options?.is_scheduled) {
        toast.success('Отложенная заметка создана');
      }

      return data as Note;
    } catch (error) {
      console.error('Error creating note:', error);
      toast.error('Ошибка создания заметки');
      return null;
    }
  };

  const updateNote = async (id: string, updates: Partial<Pick<Note, 'content' | 'is_visible'>>) => {
    try {
      const data = await notesApi.update(id, {
        content: updates.content,
        isVisible: updates.is_visible,
      });
      setNotes(prev => prev.map(n => n.id === id ? data as Note : n));
      return data as Note;
    } catch (error) {
      console.error('Error updating note:', error);
      toast.error('Ошибка обновления заметки');
      return null;
    }
  };

  const deleteNote = async (id: string) => {
    try {
      await notesApi.delete(id);
      setNotes(prev => prev.filter(n => n.id !== id));
      toast.success('Заметка удалена');
      return true;
    } catch (error) {
      console.error('Error deleting note:', error);
      toast.error('Ошибка удаления заметки');
      return false;
    }
  };

  return {
    notes,
    loading,
    createNote,
    updateNote,
    deleteNote,
    refetch: fetchNotes,
  };
}
