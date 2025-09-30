import { useState, useEffect } from "react";
import { Check, ChevronsUpDown, Search } from "lucide-react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/components/ui/command";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import { Badge } from "@/components/ui/badge";
import { apiService } from "@/services/api";

interface Book {
  id: number;
  title: string;
  author: string;
  price: number;
  category: string;
}

interface BookSelectorProps {
  selectedBooks: number[];
  onBooksChange: (bookIds: number[]) => void;
  placeholder?: string;
}

export const BookSelector = ({
  selectedBooks,
  onBooksChange,
  placeholder = "Select books for promotion..."
}: BookSelectorProps) => {
  const [open, setOpen] = useState(false);
  const [books, setBooks] = useState<Book[]>([]);
  const [loading, setLoading] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");

  // Load books when component mounts
  useEffect(() => {
    loadBooks();
  }, []);

  const loadBooks = async () => {
    try {
      setLoading(true);
      const booksData = await apiService.getAllBooks();
      if (Array.isArray(booksData)) {
        setBooks(booksData);
      } else {
        throw new Error('Invalid books data format');
      }
    } catch (error) {
      console.error('Failed to load books:', error);
      // Fallback to mock data if API fails
      setBooks([
        { id: 1, title: "The Great Gatsby", author: "F. Scott Fitzgerald", price: 15.99, category: "Fiction" },
        { id: 2, title: "To Kill a Mockingbird", author: "Harper Lee", price: 12.99, category: "Fiction" },
        { id: 3, title: "1984", author: "George Orwell", price: 14.99, category: "Fiction" },
        { id: 4, title: "Pride and Prejudice", author: "Jane Austen", price: 13.99, category: "Fiction" },
        { id: 5, title: "The Catcher in the Rye", author: "J.D. Salinger", price: 16.99, category: "Fiction" },
      ]);
    } finally {
      setLoading(false);
    }
  };

  const filteredBooks = books.filter(book =>
    book.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
    book.author.toLowerCase().includes(searchQuery.toLowerCase()) ||
    book.category.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const selectedBookObjects = books.filter(book => selectedBooks.includes(book.id));

  const handleBookToggle = (bookId: number) => {
    if (selectedBooks.includes(bookId)) {
      onBooksChange(selectedBooks.filter(id => id !== bookId));
    } else {
      onBooksChange([...selectedBooks, bookId]);
    }
  };

  const removeBook = (bookId: number) => {
    onBooksChange(selectedBooks.filter(id => id !== bookId));
  };

  return (
    <div className="space-y-2">
      <Popover open={open} onOpenChange={setOpen}>
        <PopoverTrigger asChild>
          <Button
            variant="outline"
            role="combobox"
            aria-expanded={open}
            className="w-full justify-between"
          >
            {selectedBooks.length === 0 ? placeholder : `${selectedBooks.length} book(s) selected`}
            <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
          </Button>
        </PopoverTrigger>
        <PopoverContent className="w-full p-0" align="start">
          <Command>
            <CommandInput
              placeholder="Search books..."
              value={searchQuery}
              onValueChange={setSearchQuery}
            />
            <CommandList>
              {loading ? (
                <CommandEmpty>Loading books...</CommandEmpty>
              ) : filteredBooks.length === 0 ? (
                <CommandEmpty>No books found.</CommandEmpty>
              ) : (
                <CommandGroup>
                  {filteredBooks.map((book) => (
                    <CommandItem
                      key={book.id}
                      value={`${book.title} ${book.author} ${book.category}`}
                      onSelect={() => handleBookToggle(book.id)}
                    >
                      <Check
                        className={cn(
                          "mr-2 h-4 w-4",
                          selectedBooks.includes(book.id) ? "opacity-100" : "opacity-0"
                        )}
                      />
                      <div className="flex-1">
                        <div className="font-medium">{book.title}</div>
                        <div className="text-sm text-muted-foreground">
                          by {book.author} • {book.category} • ${book.price}
                        </div>
                      </div>
                    </CommandItem>
                  ))}
                </CommandGroup>
              )}
            </CommandList>
          </Command>
        </PopoverContent>
      </Popover>

      {/* Selected Books Display */}
      {selectedBookObjects.length > 0 && (
        <div className="space-y-2">
          <div className="text-sm font-medium">Selected Books:</div>
          <div className="flex flex-wrap gap-2">
            {selectedBookObjects.map((book) => (
              <Badge
                key={book.id}
                variant="secondary"
                className="flex items-center gap-1 pr-1"
              >
                <span className="truncate max-w-[200px]">{book.title}</span>
                <Button
                  variant="ghost"
                  size="sm"
                  className="h-auto p-0 ml-1 hover:bg-transparent"
                  onClick={() => removeBook(book.id)}
                >
                  <span className="sr-only">Remove {book.title}</span>
                  ×
                </Button>
              </Badge>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};
