
ĐĂNG NHẬP VÀO TÀI KHOẢN :


POST:http:localhost :8000/api/auth/register
POST:http:localhost/api/auth/login(kèm theo token đăng nhập thành công khi đk register thành công )


Booking hàng 
POST http://localhost:8080/api/{id}/confirm
POST http://localhost:8000/{id}/cancel
POST http://localhost:8000/user/{userId}


Các số lượng loại xe
POST http://localhost:8000/api/vehicles
Get http://localhost:8000/api/vehicles/search
Put http://localhost:8000/api/vehicles/{id}
Delete http://localhost:8000/api/vehicles/{id}


đánh giá reviews xe
POST http://localhost:8000/api/{bookingId}
POST http://localhost:8000/api/vehicles/{vehicleId}/average
  

promotion
POST http://localhost:8000/api/api/promotions/apply



POST http://localhost:8080/api/bookings?userId=1&vehicleId=1&startDate=2025-10-17&endDate=2025-10-18 (cần token JWT).
POST http://localhost:8080/api/bookings/1/confirm?userId=1.
GET http://localhost:8080/api/bookings/user/1.


