import requests
import json
from django.conf import settings

class ClickPayService:
    def __init__(self):
        self.base_url = "https://secure.clickpay.com.sa/payment/request"
        self.merchant_id = getattr(settings, 'CLICKPAY_MERCHANT_ID', 'test_merchant')
        self.secret_key = getattr(settings, 'CLICKPAY_SECRET_KEY', 'test_secret')
    
    def create_payment(self, booking):
        """إنشاء طلب دفع في كليك"""
        payment_data = {
            "profile_id": self.merchant_id,
            "tran_type": "sale",
            "tran_class": "ecom",
            "cart_id": f"booking_{booking.id}",
            "cart_currency": "SAR",
            "cart_amount": float(booking.deposit_amount),
            "cart_description": f"عربون حجز {booking.venue.name_ar}",
            "paypage_lang": "ar",
            "customer_details": {
                "name": booking.customer.username,
                "email": booking.customer.email or "customer@example.com",
                "phone": booking.customer.phone or "0500000000",
                "street1": "الرياض",
                "city": "الرياض",
                "state": "الرياض",
                "country": "SA",
                "zip": "12345"
            },
            "hide_shipping": True,
            "return": f"{settings.FRONTEND_URL}/payment/success/",
            "callback": f"{settings.BACKEND_URL}/api/payments/webhook/"
        }
        
        try:
            headers = {
                "Authorization": self.secret_key,
                "Content-Type": "application/json"
            }
            
            response = requests.post(self.base_url, json=payment_data, headers=headers)
            response_data = response.json()
            
            if response_data.get('success'):
                return {
                    'success': True,
                    'payment_url': response_data['redirect_url'],
                    'transaction_id': response_data['tran_ref']
                }
            else:
                return {
                    'success': False,
                    'error': response_data.get('message', 'خطأ في إنشاء طلب الدفع')
                }
                
        except Exception as e:
            return {
                'success': False,
                'error': str(e)
            }
    
    def verify_payment(self, transaction_id):
        """التحقق من حالة الدفع"""
        try:
            verification_url = f"https://secure.clickpay.com.sa/payment/query"
            data = {
                "profile_id": self.merchant_id,
                "tran_ref": transaction_id
            }
            
            headers = {
                "Authorization": self.secret_key,
                "Content-Type": "application/json"
            }
            
            response = requests.post(verification_url, json=data, headers=headers)
            return response.json()
            
        except Exception as e:
            return {'success': False, 'error': str(e)}