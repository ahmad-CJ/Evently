from django.contrib import admin
from django.urls import path, include
from django.http import JsonResponse
from django.urls import path, include


def home(request):
    return JsonResponse({"message": "Evently API is working!"})

urlpatterns = [
    path('admin/', admin.site.urls),
    path('', home),  # صفحة الرئيسية للـ API
    path('api/venues/', include('venues.urls')),
    path('api/bookings/', include('bookings.urls')),  # أضف هذا
    path('api/auth/', include('authentication.urls')),
    
]