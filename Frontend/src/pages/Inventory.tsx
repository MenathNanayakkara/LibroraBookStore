import { useState, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Plus, Package, AlertTriangle, RefreshCw } from "lucide-react";
import { Book } from "@/types/common";
import { BookDialog } from "@/components/inventory/BookDialog";
import { BookTable } from "@/components/inventory/BookTable";
import { Card, CardContent } from "@/components/ui/card";
import { toast } from "@/hooks/use-toast";
import { apiService } from "@/services/api";
import { useApi } from "@/hooks/useApi";

const Inventory = () => {
  const [books, setBooks] = useState<Book[]>([]);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingBook, setEditingBook] = useState<Book | null>(null);

  // Load books from backend API
  const { data: booksData, loading, error, execute: loadBooks } = useApi(
    () => apiService.getBooks(),
    { immediate: true }
  );

  useEffect(() => {
    if (booksData) {
      setBooks(booksData);
    }
  }, [booksData]);

  const lowStockBooks = books.filter((b) => b.stock < 10);
  const totalStock = books.reduce((sum, b) => sum + b.stock, 0);

  const handleCreateBook = async (data: Partial<Book>) => {
    try {
      await apiService.createBook(data);
      await loadBooks(); // Reload books from API
      toast({ title: "Book Added", description: "New book has been added to inventory." });
      setDialogOpen(false);
    } catch (error) {
      toast({
        title: "Error",
        description: "Failed to create book. Please try again.",
        variant: "destructive"
      });
    }
  };

  const handleEditBook = async (data: Partial<Book>) => {
    if (!editingBook) return;
    try {
      await apiService.updateBook(editingBook.id.toString(), data);
      await loadBooks(); // Reload books from API
      setEditingBook(null);
      setDialogOpen(false); // Close the dialog after successful update
      toast({ title: "Book Updated", description: "Book details have been updated." });
    } catch (error) {
      console.error("Error updating book:", error);
      toast({
        title: "Error",
        description: "Failed to update book. Please try again.",
        variant: "destructive"
      });
    }
  };

  const handleDeleteBook = async (id: number) => {
    try {
      await apiService.deleteBook(id.toString());
      await loadBooks(); // Reload books from API
      toast({ title: "Book Removed", description: "Book has been removed from inventory." });
    } catch (error) {
      console.error("Error deleting book:", error);
      toast({
        title: "Error",
        description: "Failed to delete book. Please try again.",
        variant: "destructive"
      });
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-card">
        <div className="container mx-auto px-6 py-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold">Book Management</h1>
              <p className="text-muted-foreground mt-1">Create, update, and manage book inventory</p>
            </div>
            <div className="flex gap-2">
              <Button
                variant="outline"
                onClick={loadBooks}
                disabled={loading}
                className="gap-2"
              >
                <RefreshCw className={`h-5 w-5 ${loading ? 'animate-spin' : ''}`} />
                Refresh
              </Button>
              <Button onClick={() => { setEditingBook(null); setDialogOpen(true); }} className="gap-2">
                <Plus className="h-5 w-5" />
                Add Book
              </Button>
            </div>
          </div>
        </div>
      </header>

      <main className="container mx-auto px-6 py-8 space-y-8">
        {error && (
          <div className="bg-red-50 border border-red-200 rounded-md p-4">
            <div className="flex">
              <div className="flex-shrink-0">
                <AlertTriangle className="h-5 w-5 text-red-400" />
              </div>
              <div className="ml-3">
                <h3 className="text-sm font-medium text-red-800">
                  Error loading books
                </h3>
                <div className="mt-2 text-sm text-red-700">
                  {error}
                </div>
                <div className="mt-4">
                  <Button variant="outline" size="sm" onClick={loadBooks}>
                    Try Again
                  </Button>
                </div>
              </div>
            </div>
          </div>
        )}

        <section>
          <h2 className="text-2xl font-semibold mb-4">Stock Overview</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Books</p>
                    <h3 className="text-3xl font-bold mt-2">{books.length}</h3>
                  </div>
                  <Package className="h-12 w-12 text-blue-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Stock</p>
                    <h3 className="text-3xl font-bold mt-2">{totalStock}</h3>
                  </div>
                  <Package className="h-12 w-12 text-green-500" />
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="pt-6">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Low Stock Items</p>
                    <h3 className="text-3xl font-bold mt-2">{lowStockBooks.length}</h3>
                  </div>
                  <AlertTriangle className="h-12 w-12 text-orange-500" />
                </div>
              </CardContent>
            </Card>
          </div>
        </section>

        <section>
          <h2 className="text-2xl font-semibold mb-4">All Books</h2>
          <BookTable
            books={books}
            onEdit={(book) => { setEditingBook(book); setDialogOpen(true); }}
            onDelete={handleDeleteBook}
          />
        </section>
      </main>

      <BookDialog
        open={dialogOpen}
        onOpenChange={setDialogOpen}
        onSave={editingBook ? handleEditBook : handleCreateBook}
        book={editingBook}
      />
    </div>
  );
};

export default Inventory;
