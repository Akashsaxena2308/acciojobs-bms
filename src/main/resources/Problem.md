Problem statement
A training center offers workshops with a limited number of places. 
Build a Spring Boot API that lets an attendee register for a workshop. Save registrations in a database.


// practice workshop
// id
// title
// capacity 

//practice registrations
// id,
// workshop_id,
// attendee_id,
// Connected to workshop table using FK --> workshop id

Rules
A workshop has an ID, a title and a positive capacity. Each registration belongs to one workshop and records an attendee ID. 
You can use existing attendee IDs directly.
An attendee can register for different workshops, but can have only one registration per workshop. 
The number of registrations must stay within capacity even if people request the last place at the same time.

Sample input
Workshop 1: Spring Boot Clinic, capacity 2. Workshop 2: Git Clinic, capacity 1. Both start empty.
POST /practice/workshops/{workshopId}/registrations
{"attendeeId":101}

Expected results
Register 101 in workshop 1 → 201 with registrationId, workshopId and attendeeId.
Register 101 again → 409. Register 102 → 201. Register 103 → 409 because the workshop is full.
Register for workshop 999 → 404. Omit the attendee ID or pass 0 → 400.


// AVAILABILITY 
// WORKSHOP ID -- input
// WORKSHOP ID --> CHECK IF WORKSHOPS EXISTS --> findById --> Workshop --> New Respository 
// COUNT --> REGISTRATION --> New Respository --> countByWorkShopId --> returns count of row having given workshop id in Registration table(JPA)
// WORKSHOP CAPACITY - COUNT --> AVAILABILI-TY --> RETURN AS RESPONSE

// REGISTRATION
