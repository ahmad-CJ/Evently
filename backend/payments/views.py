from rest_framework import status
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from bookings.models import Booking, Payment
from .services import ClickPayService

@api_view(['POST'])
@permission_classes([IsAuthenticated])
def create_payment(request, booking_id):
    try:
        booking = Booking.objects.get(id=booking_id, customer=request.user)
        
        # تحقق إذا كان هناك دفع سابق
        if hasattr(booking, 'payment_info') and booking.payment_info.is_paid:
            return Response({
                'error': 'تم دفع العربون مسبقاً'
            }, status=status.HTTP_400_BAD_REQUEST)
        
        # إنشاء سجل الدفع
        payment, created = Payment.objects.get_or_create(
            booking=booking,
            defaults={
                'amount': booking.deposit_amount,
                'payment_method': 'click'
            }
        )
        
        # إنشاء طلب دفع في كليك
        clickpay_service = ClickPayService()
        payment_result = clickpay_service.create_payment(booking)
        
        if payment_result['success']:
            payment.clickpay_invoice_id = payment_result['transaction_id']
            payment.save()
            
            return Response({
                'payment_url': payment_result['payment_url'],
                'transaction_id': payment_result['transaction_id']
            })
        else:
            return Response({
                'error': payment_result['error']
            }, status=status.HTTP_400_BAD_REQUEST)
            
    except Booking.DoesNotExist:
        return Response({
            'error': 'الحجز غير موجود'
        }, status=status.HTTP_404_NOT_FOUND)
    except Exception as e:
        return Response({
            'error': str(e)
        }, status=status.HTTP_400_BAD_REQUEST)

@api_view(['POST'])
def payment_webhook(request):
    """Webhook لاستلام تحديثات الدفع من كليك"""
    try:
        data = request.data
        transaction_id = data.get('tran_ref')
        payment_status = data.get('payment_result', {}).get('response_status')
        
        if payment_status == 'A':
            # الدفع ناجح
            payment = Payment.objects.get(clickpay_invoice_id=transaction_id)
            payment.is_paid = True
            payment.paid_at = timezone.now()
            payment.transaction_id = transaction_id
            payment.payment_details = data
            payment.save()
            
            # تحديث حالة الحجز
            booking = payment.booking
            booking.payment_status = 'deposit_paid'
            booking.deposit_paid = True
            booking.save()
            
            # تسجيل في السجلات المالية
            from accounting.models import FinancialRecord
            FinancialRecord.objects.create(
                record_type='deposit',
                amount=payment.amount,
                booking=booking,
                description=f'عربون حجز {booking.venue.name_ar}'
            )
            
        return Response({'status': 'success'})
        
    except Exception as e:
        return Response({'error': str(e)}, status=status.HTTP_400_BAD_REQUEST)

@api_view(['GET'])
@permission_classes([IsAuthenticated])
def payment_status(request, booking_id):
    """التحقق من حالة الدفع"""
    try:
        booking = Booking.objects.get(id=booking_id, customer=request.user)
        payment_info = {
            'deposit_amount': booking.deposit_amount,
            'payment_status': booking.payment_status,
            'deposit_paid': booking.deposit_paid
        }
        
        if hasattr(booking, 'payment_info'):
            payment_info.update({
                'is_paid': booking.payment_info.is_paid,
                'paid_at': booking.payment_info.paid_at,
                'payment_method': booking.payment_info.payment_method
            })
            
        return Response(payment_info)
        
    except Booking.DoesNotExist:
        return Response({'error': 'الحجز غير موجود'}, status=status.HTTP_404_NOT_FOUND)