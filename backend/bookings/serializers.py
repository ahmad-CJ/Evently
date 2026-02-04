from rest_framework import serializers
from .models import Booking

class BookingSerializer(serializers.ModelSerializer):
    venue_name = serializers.CharField(source='venue.name_ar', read_only=True)
    customer_name = serializers.CharField(source='customer.username', read_only=True)
    
    class Meta:
        model = Booking
        fields = [
            'id', 'venue', 'venue_name', 'customer', 'customer_name',
            'event_date', 'event_time', 'guest_count', 'total_price',
            'commission', 'status', 'special_requests', 'created_at'
        ]
        read_only_fields = ['customer', 'status', 'commission']