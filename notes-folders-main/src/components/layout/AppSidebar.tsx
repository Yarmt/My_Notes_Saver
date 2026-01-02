import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  ChevronRight, 
  Plus, 
  FolderOpen, 
  FileText, 
  Settings, 
  LogOut,
  Search,
  Moon,
  Sun,
  Menu
} from 'lucide-react';
import { useAuth } from '@/hooks/useAuth';
import { useFolders } from '@/hooks/useFolders';
import { useGroups } from '@/hooks/useGroups';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Avatar, AvatarFallback } from '@/components/ui/avatar';
import { CreateFolderDialog } from '@/components/dialogs/CreateFolderDialog';
import { CreateGroupDialog } from '@/components/dialogs/CreateGroupDialog';
import { cn } from '@/lib/utils';

interface AppSidebarProps {
  selectedGroupId: string | null;
  onSelectGroup: (groupId: string) => void;
  isOpen: boolean;
  onToggle: () => void;
}

export function AppSidebar({ selectedGroupId, onSelectGroup, isOpen, onToggle }: AppSidebarProps) {
  const navigate = useNavigate();
  const { user, signOut } = useAuth();
  const { folders } = useFolders();
  const { groups } = useGroups();
  const [searchQuery, setSearchQuery] = useState('');
  const [expandedFolders, setExpandedFolders] = useState<Set<string>>(new Set());
  const [isDark, setIsDark] = useState(false);
  const [showCreateFolder, setShowCreateFolder] = useState(false);
  const [showCreateGroup, setShowCreateGroup] = useState(false);
  const [createGroupFolderId, setCreateGroupFolderId] = useState<string | null>(null);

  const toggleFolder = (folderId: string) => {
    setExpandedFolders(prev => {
      const next = new Set(prev);
      if (next.has(folderId)) {
        next.delete(folderId);
      } else {
        next.add(folderId);
      }
      return next;
    });
  };

  const toggleTheme = () => {
    setIsDark(!isDark);
    document.documentElement.classList.toggle('dark');
  };

  const handleSignOut = async () => {
    await signOut();
    navigate('/auth');
  };

  const filteredFolders = folders.filter(f => 
    f.name.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const getGroupsForFolder = (folderId: string) => {
    return groups.filter(g => g.folder_id === folderId);
  };

  const ungroupedGroups = groups.filter(g => !g.folder_id);

  const handleCreateGroupInFolder = (folderId: string | null) => {
    setCreateGroupFolderId(folderId);
    setShowCreateGroup(true);
  };

  const userInitial = user?.email?.charAt(0).toUpperCase() || 'U';

  return (
    <>
      <aside 
        className={cn(
          "h-screen bg-sidebar border-r border-sidebar-border flex flex-col transition-all duration-300",
          isOpen ? "w-72" : "w-0 md:w-16"
        )}
      >
        {/* Header */}
        <div className="p-3 border-b border-sidebar-border flex items-center gap-2">
          <Button 
            variant="ghost" 
            size="icon" 
            className="shrink-0"
            onClick={onToggle}
          >
            <Menu className="h-5 w-5" />
          </Button>
          {isOpen && (
            <div className="flex-1 flex items-center gap-2 animate-fade-in">
              <div className="w-8 h-8 bg-primary rounded-lg flex items-center justify-center">
                <FileText className="w-4 h-4 text-primary-foreground" />
              </div>
              <span className="font-semibold text-sidebar-foreground">NoteHub</span>
            </div>
          )}
        </div>

        {isOpen && (
          <>
            {/* Search */}
            <div className="p-3 animate-fade-in">
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  placeholder="Поиск..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  className="pl-9 bg-sidebar-accent border-0"
                />
              </div>
            </div>

            {/* Folders & Groups */}
            <ScrollArea className="flex-1 px-2">
              <div className="space-y-1 py-2">
                {/* Create buttons */}
                <div className="flex gap-2 px-2 mb-3">
                  <Button 
                    variant="outline" 
                    size="sm" 
                    className="flex-1 justify-start gap-2"
                    onClick={() => setShowCreateFolder(true)}
                  >
                    <Plus className="h-4 w-4" />
                    Папка
                  </Button>
                  <Button 
                    variant="outline" 
                    size="sm" 
                    className="flex-1 justify-start gap-2"
                    onClick={() => handleCreateGroupInFolder(null)}
                  >
                    <Plus className="h-4 w-4" />
                    Группа
                  </Button>
                </div>

                {/* Folders */}
                {filteredFolders.map((folder) => (
                  <Collapsible
                    key={folder.id}
                    open={expandedFolders.has(folder.id)}
                    onOpenChange={() => toggleFolder(folder.id)}
                  >
                    <CollapsibleTrigger asChild>
                      <Button
                        variant="ghost"
                        className="w-full justify-start gap-2 px-2 hover:bg-sidebar-accent"
                      >
                        <ChevronRight 
                          className={cn(
                            "h-4 w-4 transition-transform",
                            expandedFolders.has(folder.id) && "rotate-90"
                          )} 
                        />
                        <span className="text-lg">{folder.icon}</span>
                        <span className="flex-1 text-left truncate">{folder.name}</span>
                        <Button
                          variant="ghost"
                          size="icon"
                          className="h-6 w-6 opacity-0 group-hover:opacity-100"
                          onClick={(e) => {
                            e.stopPropagation();
                            handleCreateGroupInFolder(folder.id);
                          }}
                        >
                          <Plus className="h-3 w-3" />
                        </Button>
                      </Button>
                    </CollapsibleTrigger>
                    <CollapsibleContent className="pl-4 space-y-1">
                      {getGroupsForFolder(folder.id).map((group) => (
                        <Button
                          key={group.id}
                          variant={selectedGroupId === group.id ? "secondary" : "ghost"}
                          className={cn(
                            "w-full justify-start gap-2 px-2",
                            selectedGroupId === group.id && "bg-sidebar-accent"
                          )}
                          onClick={() => onSelectGroup(group.id)}
                        >
                          <span className="text-lg">{group.icon}</span>
                          <span className="flex-1 text-left truncate">{group.name}</span>
                        </Button>
                      ))}
                      {getGroupsForFolder(folder.id).length === 0 && (
                        <p className="text-xs text-muted-foreground px-2 py-1">
                          Нет групп
                        </p>
                      )}
                    </CollapsibleContent>
                  </Collapsible>
                ))}

                {/* Ungrouped Groups */}
                {ungroupedGroups.length > 0 && (
                  <div className="pt-2 border-t border-sidebar-border mt-2">
                    <p className="text-xs text-muted-foreground px-2 py-1 uppercase tracking-wider">
                      Без папки
                    </p>
                    {ungroupedGroups.map((group) => (
                      <Button
                        key={group.id}
                        variant={selectedGroupId === group.id ? "secondary" : "ghost"}
                        className={cn(
                          "w-full justify-start gap-2 px-2",
                          selectedGroupId === group.id && "bg-sidebar-accent"
                        )}
                        onClick={() => onSelectGroup(group.id)}
                      >
                        <span className="text-lg">{group.icon}</span>
                        <span className="flex-1 text-left truncate">{group.name}</span>
                      </Button>
                    ))}
                  </div>
                )}

                {folders.length === 0 && groups.length === 0 && (
                  <div className="text-center py-8 text-muted-foreground">
                    <FolderOpen className="h-12 w-12 mx-auto mb-2 opacity-50" />
                    <p className="text-sm">Пока пусто</p>
                    <p className="text-xs">Создайте папку или группу</p>
                  </div>
                )}
              </div>
            </ScrollArea>

            {/* Footer */}
            <div className="p-3 border-t border-sidebar-border">
              <div className="flex items-center gap-2">
                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <Button variant="ghost" className="flex-1 justify-start gap-2 px-2">
                      <Avatar className="h-8 w-8">
                        <AvatarFallback className="bg-primary text-primary-foreground text-sm">
                          {userInitial}
                        </AvatarFallback>
                      </Avatar>
                      <span className="flex-1 text-left truncate text-sm">
                        {user?.email}
                      </span>
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="start" className="w-56">
                    <DropdownMenuItem>
                      <Settings className="mr-2 h-4 w-4" />
                      Настройки
                    </DropdownMenuItem>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem onClick={handleSignOut}>
                      <LogOut className="mr-2 h-4 w-4" />
                      Выйти
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
                <Button variant="ghost" size="icon" onClick={toggleTheme}>
                  {isDark ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
                </Button>
              </div>
            </div>
          </>
        )}
      </aside>

      <CreateFolderDialog 
        open={showCreateFolder} 
        onOpenChange={setShowCreateFolder} 
      />
      <CreateGroupDialog 
        open={showCreateGroup} 
        onOpenChange={setShowCreateGroup}
        folderId={createGroupFolderId}
      />
    </>
  );
}
