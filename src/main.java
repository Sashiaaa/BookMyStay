import java.util.LinkedList;
import java.util.Queue;

class Reservation
{

    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType)
    {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName()
    {
        return guestName;
    }

    public String getRoomType()
    {
        return roomType;
    }

    public void display()
    {
        System.out.println("Guest: " + guestName + " | Requested Room: " + roomType);
    }
}

class BookingRequestQueue
{

    private Queue<Reservation> queue;

    public BookingRequestQueue()
    {
        queue = new LinkedList<>();
    }

    public void addRequest(Reservation reservation)
    {
        queue.offer(reservation);
        System.out.println("Request added for " + reservation.getGuestName());
    }

    public void viewRequests()
    {
        System.out.println("\n=== Booking Request Queue ===");

        if (queue.isEmpty())
        {
            System.out.println("No pending requests.");
            return;
        }

        for (Reservation r : queue)
        {
            r.display();
        }
    }

    public Reservation peekNextRequest()
    {
        return queue.peek();
    }
}

public class main
{

    public static void main(String[] args)
    {

        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        bookingQueue.addRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.addRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite Room"));

        bookingQueue.viewRequests();

        System.out.println("\nApplication terminated.");
    }
}