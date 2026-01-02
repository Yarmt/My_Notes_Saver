import { Group } from '@/hooks/useGroups';
import { Button } from '@/components/ui/button';
import { 
  DropdownMenu, 
  DropdownMenuContent, 
  DropdownMenuItem, 
  DropdownMenuTrigger 
} from '@/components/ui/dropdown-menu';
import { MoreVertical, Settings, Trash2, Edit } from 'lucide-react';

interface GroupHeaderProps {
  group: Group;
  onEdit?: () => void;
  onDelete?: () => void;
}

export function GroupHeader({ group, onEdit, onDelete }: GroupHeaderProps) {
  return (
    <header className="h-16 border-b bg-card flex items-center px-4 gap-3 shadow-sm">
      <div className="w-10 h-10 rounded-full bg-primary/10 flex items-center justify-center text-xl">
        {group.icon}
      </div>
      <div className="flex-1 min-w-0">
        <h1 className="font-semibold text-lg truncate">{group.name}</h1>
        {group.description && (
          <p className="text-xs text-muted-foreground truncate">{group.description}</p>
        )}
      </div>
      <DropdownMenu>
        <DropdownMenuTrigger asChild>
          <Button variant="ghost" size="icon">
            <MoreVertical className="h-5 w-5" />
          </Button>
        </DropdownMenuTrigger>
        <DropdownMenuContent align="end">
          <DropdownMenuItem onClick={onEdit}>
            <Edit className="mr-2 h-4 w-4" />
            Редактировать
          </DropdownMenuItem>
          <DropdownMenuItem onClick={onDelete} className="text-destructive">
            <Trash2 className="mr-2 h-4 w-4" />
            Удалить группу
          </DropdownMenuItem>
        </DropdownMenuContent>
      </DropdownMenu>
    </header>
  );
}
