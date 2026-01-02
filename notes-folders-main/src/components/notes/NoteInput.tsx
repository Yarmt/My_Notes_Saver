import { useState, useRef } from 'react';
import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { 
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { Calendar } from '@/components/ui/calendar';
import { Label } from '@/components/ui/label';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { 
  Paperclip, 
  Image as ImageIcon, 
  Mic, 
  Video, 
  Send, 
  Clock,
  Link as LinkIcon,
  X,
  Loader2
} from 'lucide-react';
import { useAuth } from '@/hooks/useAuth';
import { toast } from 'sonner';
import { Note } from '@/hooks/useNotes';
import { cn } from '@/lib/utils';
import { filesApi } from '@/lib/api';

interface NoteInputProps {
  onSend: (
    content: string, 
    type: Note['type'], 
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
  ) => Promise<Note | null>;
  disabled?: boolean;
}

export function NoteInput({ onSend, disabled }: NoteInputProps) {
  const { user } = useAuth();
  const [content, setContent] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [showSchedule, setShowSchedule] = useState(false);
  const [scheduleDate, setScheduleDate] = useState<Date | undefined>();
  const [scheduleType, setScheduleType] = useState<Note['scheduled_type']>('reminder');
  const [attachment, setAttachment] = useState<{ file: File; type: Note['type'] } | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const handleSend = async () => {
    if ((!content.trim() && !attachment) || disabled) return;

    setIsLoading(true);

    let fileUrl: string | undefined;
    let fileName: string | undefined;

    // Upload file if attached
    if (attachment && user) {
      try {
        const uploadResult = await filesApi.upload(attachment.file);
        fileUrl = filesApi.getUrl(uploadResult.id);
        fileName = attachment.file.name;
      } catch (error) {
        toast.error('Ошибка загрузки файла');
        setIsLoading(false);
        return;
      }
    }

    const result = await onSend(
      content.trim(),
      attachment?.type || 'text',
      {
        file_url: fileUrl,
        file_name: fileName,
        is_scheduled: showSchedule && scheduleDate !== undefined,
        scheduled_at: scheduleDate?.toISOString(),
        scheduled_type: showSchedule ? scheduleType : undefined,
      }
    );

    setIsLoading(false);

    if (result) {
      setContent('');
      setAttachment(null);
      setShowSchedule(false);
      setScheduleDate(undefined);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSend();
    }
  };

  const handleFileSelect = (type: Note['type']) => {
    if (fileInputRef.current) {
      let accept = '*/*';
      switch (type) {
        case 'image':
          accept = 'image/*';
          break;
        case 'audio':
          accept = 'audio/*';
          break;
        case 'video':
          accept = 'video/*';
          break;
      }
      fileInputRef.current.accept = accept;
      fileInputRef.current.dataset.type = type;
      fileInputRef.current.click();
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    const type = e.target.dataset.type as Note['type'];
    
    if (file) {
      if (file.size > 50 * 1024 * 1024) {
        toast.error('Файл слишком большой (максимум 50MB)');
        return;
      }
      setAttachment({ file, type });
    }
  };

  const removeAttachment = () => {
    setAttachment(null);
  };

  return (
    <div className="border-t bg-card p-4">
      <div className="max-w-3xl mx-auto">
        {/* Attachment preview */}
        {attachment && (
          <div className="mb-3 p-2 bg-secondary rounded-lg flex items-center gap-2 animate-fade-in">
            {attachment.type === 'image' && <ImageIcon className="h-4 w-4 text-primary" />}
            {attachment.type === 'audio' && <Mic className="h-4 w-4 text-primary" />}
            {attachment.type === 'video' && <Video className="h-4 w-4 text-primary" />}
            {attachment.type === 'file' && <Paperclip className="h-4 w-4 text-primary" />}
            <span className="flex-1 text-sm truncate">{attachment.file.name}</span>
            <Button variant="ghost" size="icon" className="h-6 w-6" onClick={removeAttachment}>
              <X className="h-4 w-4" />
            </Button>
          </div>
        )}

        {/* Schedule indicator */}
        {showSchedule && scheduleDate && (
          <div className="mb-3 p-2 bg-accent rounded-lg flex items-center gap-2 animate-fade-in">
            <Clock className="h-4 w-4 text-accent-foreground" />
            <span className="flex-1 text-sm text-accent-foreground">
              Отправка: {scheduleDate.toLocaleString('ru')} ({scheduleType === 'reminder' ? 'напоминание' : scheduleType === 'hidden' ? 'скрытое' : 'оба'})
            </span>
            <Button 
              variant="ghost" 
              size="icon" 
              className="h-6 w-6" 
              onClick={() => {
                setShowSchedule(false);
                setScheduleDate(undefined);
              }}
            >
              <X className="h-4 w-4" />
            </Button>
          </div>
        )}

        <div className="flex items-end gap-2">
          {/* Attachment buttons */}
          <div className="flex gap-1">
            <Button 
              variant="ghost" 
              size="icon" 
              onClick={() => handleFileSelect('image')}
              disabled={disabled || isLoading}
              className="text-muted-foreground hover:text-primary"
            >
              <ImageIcon className="h-5 w-5" />
            </Button>
            <Button 
              variant="ghost" 
              size="icon" 
              onClick={() => handleFileSelect('audio')}
              disabled={disabled || isLoading}
              className="text-muted-foreground hover:text-primary"
            >
              <Mic className="h-5 w-5" />
            </Button>
            <Button 
              variant="ghost" 
              size="icon" 
              onClick={() => handleFileSelect('video')}
              disabled={disabled || isLoading}
              className="text-muted-foreground hover:text-primary"
            >
              <Video className="h-5 w-5" />
            </Button>
            <Button 
              variant="ghost" 
              size="icon" 
              onClick={() => handleFileSelect('file')}
              disabled={disabled || isLoading}
              className="text-muted-foreground hover:text-primary"
            >
              <Paperclip className="h-5 w-5" />
            </Button>
          </div>

          {/* Text input */}
          <Textarea
            placeholder="Напишите заметку..."
            value={content}
            onChange={(e) => setContent(e.target.value)}
            onKeyDown={handleKeyDown}
            disabled={disabled || isLoading}
            className="flex-1 min-h-[44px] max-h-32 resize-none"
            rows={1}
          />

          {/* Schedule button */}
          <Popover open={showSchedule} onOpenChange={setShowSchedule}>
            <PopoverTrigger asChild>
              <Button 
                variant="ghost" 
                size="icon"
                disabled={disabled || isLoading}
                className={cn(
                  "text-muted-foreground hover:text-primary",
                  scheduleDate && "text-warning"
                )}
              >
                <Clock className="h-5 w-5" />
              </Button>
            </PopoverTrigger>
            <PopoverContent className="w-auto p-4" align="end">
              <div className="space-y-4">
                <h4 className="font-medium text-sm">Отложенная заметка</h4>
                <Calendar
                  mode="single"
                  selected={scheduleDate}
                  onSelect={setScheduleDate}
                  disabled={(date) => date < new Date()}
                />
                <div className="space-y-2">
                  <Label>Тип</Label>
                  <RadioGroup value={scheduleType || 'reminder'} onValueChange={(v) => setScheduleType(v as Note['scheduled_type'])}>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="reminder" id="reminder" />
                      <Label htmlFor="reminder" className="font-normal">Напоминание</Label>
                    </div>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="hidden" id="hidden" />
                      <Label htmlFor="hidden" className="font-normal">Скрытое до времени</Label>
                    </div>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="both" id="both" />
                      <Label htmlFor="both" className="font-normal">Оба варианта</Label>
                    </div>
                  </RadioGroup>
                </div>
              </div>
            </PopoverContent>
          </Popover>

          {/* Send button */}
          <Button 
            size="icon"
            onClick={handleSend}
            disabled={(!content.trim() && !attachment) || disabled || isLoading}
          >
            {isLoading ? (
              <Loader2 className="h-5 w-5 animate-spin" />
            ) : (
              <Send className="h-5 w-5" />
            )}
          </Button>
        </div>

        <input
          ref={fileInputRef}
          type="file"
          className="hidden"
          onChange={handleFileChange}
        />
      </div>
    </div>
  );
}
