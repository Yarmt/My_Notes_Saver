import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { useGroups } from '@/hooks/useGroups';
import { useNotes } from '@/hooks/useNotes';
import { AppSidebar } from '@/components/layout/AppSidebar';
import { NotesFeed } from '@/components/notes/NotesFeed';
import { NoteInput } from '@/components/notes/NoteInput';
import { GroupHeader } from '@/components/notes/GroupHeader';
import { Loader2, BookOpen } from 'lucide-react';

const Index = () => {
  const navigate = useNavigate();
  const { user, loading: authLoading } = useAuth();
  const { groups, getGroup, deleteGroup } = useGroups();
  const [selectedGroupId, setSelectedGroupId] = useState<string | null>(null);
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const { notes, loading: notesLoading, createNote, deleteNote } = useNotes(selectedGroupId);

  useEffect(() => {
    if (!authLoading && !user) {
      navigate('/auth');
    }
  }, [user, authLoading, navigate]);

  useEffect(() => {
    if (groups.length > 0 && !selectedGroupId) {
      setSelectedGroupId(groups[0].id);
    }
  }, [groups, selectedGroupId]);

  const selectedGroup = selectedGroupId ? getGroup(selectedGroupId) : null;

  const handleDeleteGroup = async () => {
    if (selectedGroupId) {
      await deleteGroup(selectedGroupId);
      setSelectedGroupId(groups.find(g => g.id !== selectedGroupId)?.id || null);
    }
  };

  if (authLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-background">
        <Loader2 className="h-8 w-8 animate-spin text-primary" />
      </div>
    );
  }

  if (!user) return null;

  return (
    <div className="min-h-screen flex w-full bg-background">
      <AppSidebar 
        selectedGroupId={selectedGroupId}
        onSelectGroup={setSelectedGroupId}
        isOpen={sidebarOpen}
        onToggle={() => setSidebarOpen(!sidebarOpen)}
      />
      
      <main className="flex-1 flex flex-col min-w-0">
        {selectedGroup ? (
          <>
            <GroupHeader 
              group={selectedGroup} 
              onDelete={handleDeleteGroup}
            />
            <NotesFeed 
              notes={notes} 
              loading={notesLoading}
              onDeleteNote={deleteNote}
            />
            <NoteInput onSend={createNote} />
          </>
        ) : (
          <div className="flex-1 flex items-center justify-center">
            <div className="text-center text-muted-foreground">
              <BookOpen className="h-16 w-16 mx-auto mb-4 opacity-30" />
              <p className="text-lg font-medium">Выберите или создайте группу</p>
              <p className="text-sm">Используйте боковую панель слева</p>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};

export default Index;
