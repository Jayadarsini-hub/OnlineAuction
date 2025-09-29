package ass21;
import java.util.*;

//===== Person Superclass =====
abstract class Person {
 protected int id;
 protected String name;

 public Person(int id, String name) {
     this.id = id;
     this.name = name;
 }

 public String getName() { return name; }

 @Override
 public String toString() { return name; }
}

//===== Seller =====
class Seller extends Person {
 private List<AuctionItem> items = new ArrayList<>();

 public Seller(int id, String name) { super(id, name); }

 public void addItem(AuctionItem item) { items.add(item); }

 public List<AuctionItem> getItems() { return items; }
}

//===== Bidder =====
class Bidder extends Person {
 private List<Bid> bids = new ArrayList<>();

 public Bidder(int id, String name) { super(id, name); }

 public void placeBid(Auction auction, double amount) {
     Bid bid = new Bid(auction, this, amount);
     if (auction.addBid(bid)) {
         bids.add(bid);
         System.out.println("✅ Bid placed: " + amount);
     } else {
         System.out.println("❌ Bid rejected. Must be higher & within auction time.");
     }
 }
}

//===== Auction Item =====
class AuctionItem {
 private int itemId;
 private String name;
 private double basePrice;

 public AuctionItem(int itemId, String name, double basePrice) {
     this.itemId = itemId;
     this.name = name;
     this.basePrice = basePrice;
 }

 public int getItemId() { return itemId; }
 public String getName() { return name; }
 public double getBasePrice() { return basePrice; }

 @Override
 public String toString() {
     return name + " (Base: " + basePrice + ")";
 }
}

//===== Bid =====
class Bid {
 private static int counter = 1;
 private int bidId;
 private double amount;
 private Bidder bidder;
 private Auction auction;

 public Bid(Auction auction, Bidder bidder, double amount) {
     this.bidId = counter++;
     this.auction = auction;
     this.bidder = bidder;
     this.amount = amount;
 }

 public double getAmount() { return amount; }
 public Bidder getBidder() { return bidder; }

 @Override
 public String toString() {
     return "Bid#" + bidId + ": " + amount + " by " + bidder;
 }
}

//===== Auction =====
class Auction {
 private static int counter = 1;
 private int auctionId;
 private AuctionItem item;
 private Seller seller;
 private List<Bid> bids = new ArrayList<>();
 private Date startTime;
 private Date endTime;
 private boolean isClosed = false;

 public Auction(AuctionItem item, Seller seller, Date start, Date end) {
     this.auctionId = counter++;
     this.item = item;
     this.seller = seller;
     this.startTime = start;
     this.endTime = end;
 }

 public boolean addBid(Bid bid) {
     Date now = new Date();
     if (isClosed || now.before(startTime) || now.after(endTime)) return false;
     if (bids.isEmpty() && bid.getAmount() >= item.getBasePrice()
      || !bids.isEmpty() && bid.getAmount() > getHighestBid().getAmount()) {
         bids.add(bid);
         return true;
     }
     return false;
 }

 public Bid getHighestBid() {
     if (bids.isEmpty()) return null;
     return Collections.max(bids, Comparator.comparingDouble(Bid::getAmount));
 }

 public void closeAuction() {
     isClosed = true;
     Bid highest = getHighestBid();
     if (highest != null) {
         System.out.println("🏆 Auction closed! Winner: " + highest.getBidder() 
                            + " | Price: " + highest.getAmount());
         Settlement settlement = new Settlement(new Winner(highest.getBidder(), highest));
         settlement.settlePayment();
     } else {
         System.out.println("⚠ Auction closed with no bids.");
     }
 }

 @Override
 public String toString() {
     return "Auction#" + auctionId + " | Item: " + item + " | Seller: " + seller.getName();
 }
}

//===== Winner =====
class Winner {
 private Bidder bidder;
 private Bid bid;

 public Winner(Bidder bidder, Bid bid) {
     this.bidder = bidder;
     this.bid = bid;
 }

 @Override
 public String toString() {
     return bidder + " (Final Price: " + bid.getAmount() + ")";
 }
}

//===== Settlement =====
class Settlement {
 private Winner winner;
 private String status;

 public Settlement(Winner winner) {
     this.winner = winner;
     this.status = "Pending";
 }

 public void settlePayment() {
     status = "✅ Payment Done - Item Transferred";
     System.out.println("Settlement: " + winner + " | Status: " + status);
 }
}

//===== Main System =====
public class AuctionSystem {
 private static List<Seller> sellers = new ArrayList<>();
 private static List<Bidder> bidders = new ArrayList<>();
 private static List<Auction> auctions = new ArrayList<>();

 public static void main(String[] args) {
     Scanner sc = new Scanner(System.in);
     int choice;
     do {
         System.out.println("\n===== ONLINE AUCTION MENU =====");
         System.out.println("1. Add Seller");
         System.out.println("2. Add Item");
         System.out.println("3. Create Auction");
         System.out.println("4. Register Bidder");
         System.out.println("5. Place Bid");
         System.out.println("6. Close Auction");
         System.out.println("7. Display Auctions");
         System.out.println("8. Exit");
         System.out.print("Enter choice: ");
         choice = sc.nextInt();

         switch(choice) {
             case 1:
                 System.out.print("Enter Seller Name: ");
                 sellers.add(new Seller(sellers.size()+1, sc.next()));
                 break;
             case 2:
                 if (sellers.isEmpty()) { System.out.println("❌ No sellers yet."); break; }
                 System.out.print("Enter Item Name: ");
                 String iname = sc.next();
                 System.out.print("Enter Base Price: ");
                 double price = sc.nextDouble();
                 sellers.get(0).addItem(new AuctionItem(1, iname, price)); 
                 System.out.println("✅ Item added to Seller.");
                 break;
             case 3:
                 if (sellers.isEmpty()) { System.out.println("❌ No sellers available."); break; }
                 Date start = new Date();
                 Calendar c = Calendar.getInstance();
                 c.add(Calendar.MINUTE, 1); // Auction runs 1 minute
                 Date end = c.getTime();
                 Auction auc = new Auction(new AuctionItem(1,"Laptop",5000), sellers.get(0), start, end);
                 auctions.add(auc);
                 System.out.println("✅ Auction created!");
                 break;
             case 4:
                 System.out.print("Enter Bidder Name: ");
                 bidders.add(new Bidder(bidders.size()+1, sc.next()));
                 break;
             case 5:
                 if (auctions.isEmpty() || bidders.isEmpty()) { 
                     System.out.println("❌ No auctions or bidders."); break; 
                 }
                 System.out.print("Enter Bid Amount: ");
                 double amt = sc.nextDouble();
                 bidders.get(0).placeBid(auctions.get(0), amt);
                 break;
             case 6:
                 if (!auctions.isEmpty()) auctions.get(0).closeAuction();
                 break;
             case 7:
                 auctions.forEach(System.out::println);
                 break;
             case 8:
                 System.out.println("Exiting...");
                 break;
             default:
                 System.out.println("❌ Invalid choice.");
         }
     } while(choice != 8);
     sc.close();
 }
}

