package hostel.domain;

public class Room {
    private String roomId;       // lowercase d — matches Taimoor's getter
    private String roomNumber;
    private String block;
    private String floor;
    private String type;         // Single/Double/Triple/Quad
    private int    capacity;
    private int    occupied;
    private String gender;
    private String status;

    public Room(String roomId, String roomNumber, String block, String floor,
                String type, int capacity, int occupied, String gender, String status) {
        this.roomId     = roomId;
        this.roomNumber = roomNumber;
        this.block      = block;
        this.floor      = floor;
        this.type       = type;
        this.capacity   = capacity;
        this.occupied   = occupied;
        this.gender     = gender;
        this.status     = status;
    }

    // Convenience constructor used by DAO in MVP (older schema)
    public Room(String roomId, String roomNumber, int capacity, String gender, int occupied, String status) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.occupied = occupied;
        this.gender = gender;
        this.status = status;
        this.block = "";
        this.floor = "";
        this.type = "";
    }

    public boolean isAvailable()    { return occupied < capacity; }
    public int getAvailableSpots()  { return capacity - occupied; }

    public String getRoomId()       { return roomId; }
    public String getRoomNumber()   { return roomNumber; }
    public String getBlock()        { return block; }
    public String getFloor()        { return floor; }
    public String getType()         { return type; }
    public int    getCapacity()     { return capacity; }
    public int    getOccupied()     { return occupied; }
    public String getGender()       { return gender; }
    public String getStatus()       { return status; }
    public void   setStatus(String s){ this.status = s; }
    public void   incrementOccupied(){ this.occupied++; }
}