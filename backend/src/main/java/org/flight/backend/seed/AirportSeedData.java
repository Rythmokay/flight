package org.flight.backend.seed;

import org.flight.backend.model.Airport;

import java.util.List;

final class AirportSeedData {

    private AirportSeedData() {
    }

    /**
     * Each airport is written as: 3-letter code, 4-letter code, airport name, city, country,
     * country code, time zone, latitude, longitude.
     */
    static List<Airport> airports() {
        return List.of(
                new Airport("DEL", "VIDP", "Indira Gandhi International Airport", "New Delhi", "India", "IN", "Asia/Kolkata", 28.5562, 77.1000),
                new Airport("BOM", "VABB", "Chhatrapati Shivaji Maharaj International Airport", "Mumbai", "India", "IN", "Asia/Kolkata", 19.0896, 72.8656),
                new Airport("BLR", "VOBL", "Kempegowda International Airport", "Bengaluru", "India", "IN", "Asia/Kolkata", 13.1986, 77.7066),
                new Airport("MAA", "VOMM", "Chennai International Airport", "Chennai", "India", "IN", "Asia/Kolkata", 12.9941, 80.1709),
                new Airport("HYD", "VOHS", "Rajiv Gandhi International Airport", "Hyderabad", "India", "IN", "Asia/Kolkata", 17.2403, 78.4294),
                new Airport("CCU", "VECC", "Netaji Subhas Chandra Bose International Airport", "Kolkata", "India", "IN", "Asia/Kolkata", 22.6547, 88.4467),
                new Airport("GOI", "VOGO", "Goa International Airport", "Goa", "India", "IN", "Asia/Kolkata", 15.3808, 73.8314),
                new Airport("COK", "VOCI", "Cochin International Airport", "Kochi", "India", "IN", "Asia/Kolkata", 10.1520, 76.4019),
                new Airport("AMD", "VAAH", "Sardar Vallabhbhai Patel International Airport", "Ahmedabad", "India", "IN", "Asia/Kolkata", 23.0772, 72.6347),
                new Airport("PNQ", "VAPO", "Pune International Airport", "Pune", "India", "IN", "Asia/Kolkata", 18.5822, 73.9197),
                new Airport("JAI", "VIJP", "Jaipur International Airport", "Jaipur", "India", "IN", "Asia/Kolkata", 26.8242, 75.8122),
                new Airport("LKO", "VILK", "Chaudhary Charan Singh International Airport", "Lucknow", "India", "IN", "Asia/Kolkata", 26.7606, 80.8893),
                new Airport("DXB", "OMDB", "Dubai International Airport", "Dubai", "United Arab Emirates", "AE", "Asia/Dubai", 25.2532, 55.3657),
                new Airport("DOH", "OTHH", "Hamad International Airport", "Doha", "Qatar", "QA", "Asia/Qatar", 25.2731, 51.6081),
                new Airport("SIN", "WSSS", "Singapore Changi Airport", "Singapore", "Singapore", "SG", "Asia/Singapore", 1.3644, 103.9915),
                new Airport("BKK", "VTBS", "Suvarnabhumi Airport", "Bangkok", "Thailand", "TH", "Asia/Bangkok", 13.6900, 100.7501),
                new Airport("LHR", "EGLL", "Heathrow Airport", "London", "United Kingdom", "GB", "Europe/London", 51.4700, -0.4543)
        );
    }
}
